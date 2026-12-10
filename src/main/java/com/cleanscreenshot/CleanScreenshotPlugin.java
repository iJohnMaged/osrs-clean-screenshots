package com.cleanscreenshot;

import com.google.inject.Provides;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.inject.Inject;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.events.BeforeRender;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.client.callback.RenderCallbackManager;
import net.runelite.client.chat.ChatMessageManager;
import net.runelite.client.chat.QueuedMessage;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ScreenshotTaken;
import net.runelite.client.input.KeyManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.DrawManager;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.HotkeyListener;
import net.runelite.client.util.ImageCapture;
import net.runelite.client.util.ImageUtil;

@Slf4j
@PluginDescriptor(
	name = "Clean Screenshots",
	description = "Hotkey screenshot of the game world without the interface",
	tags = {"screenshot", "clean", "hide", "ui", "photo"}
)
public class CleanScreenshotPlugin extends Plugin
{
	private static final String FILE_NAME = "Clean";

	@Inject
	private Client client;

	@Inject
	private CleanScreenshotConfig config;

	@Inject
	private KeyManager keyManager;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private DrawManager drawManager;

	@Inject
	private RenderCallbackManager renderCallbackManager;

	@Inject
	private ImageCapture imageCapture;

	@Inject
	private ChatMessageManager chatMessageManager;

	@Inject
	private ScheduledExecutorService executor;

	@Inject
	private EntityFilter entityFilter;

	@Inject
	private SceneCaptureOverlay sceneCaptureOverlay;

	@Inject
	private UiClearOverlay uiClearOverlay;

	@Inject
	private FlashOverlay flashOverlay;

	/** Set by the hotkey (AWT thread), consumed at the start of the next frame (client thread). */
	private final AtomicBoolean requested = new AtomicBoolean();

	/** What the current frame does for the screenshot. Client thread only; lasts one frame. */
	@Getter
	private CaptureMode mode = CaptureMode.NONE;

	/** Images handed to ImageCapture, so our ScreenshotTaken events can be told apart. */
	private final Set<BufferedImage> pendingSaves = Collections.newSetFromMap(new ConcurrentHashMap<>());

	private final HotkeyListener hotkeyListener = new HotkeyListener(() -> config.hotkey())
	{
		@Override
		public void hotkeyPressed()
		{
			requested.set(true);
		}
	};

	@Override
	protected void startUp()
	{
		overlayManager.add(sceneCaptureOverlay);
		overlayManager.add(uiClearOverlay);
		overlayManager.add(flashOverlay);
		renderCallbackManager.register(entityFilter);
		keyManager.registerKeyListener(hotkeyListener);
	}

	@Override
	protected void shutDown()
	{
		keyManager.unregisterKeyListener(hotkeyListener);
		renderCallbackManager.unregister(entityFilter);
		overlayManager.remove(flashOverlay);
		overlayManager.remove(uiClearOverlay);
		overlayManager.remove(sceneCaptureOverlay);
		requested.set(false);
		mode = CaptureMode.NONE;
		entityFilter.setActive(false);
		flashOverlay.reset();
		pendingSaves.clear();
	}

	@Subscribe
	public void onBeforeRender(BeforeRender event)
	{
		// Whatever the previous frame did, it is over now
		boolean capture = requested.getAndSet(false) && client.getGameState() == GameState.LOGGED_IN;
		mode = capture ? CaptureMode.select(client.isGpu(), config.keepUi()) : CaptureMode.NONE;
		entityFilter.setActive(capture);

		if (mode == CaptureMode.GPU_CLEAR || mode == CaptureMode.FULL_FRAME)
		{
			// Fires at the end of this same frame, after the UI buffer was cleared (or not)
			boolean cropToViewport = mode == CaptureMode.GPU_CLEAR;
			drawManager.requestNextFrameListener(image -> onFrame(image, cropToViewport));
		}
	}

	/** Called by {@link SceneCaptureOverlay} with the clean CPU scene. */
	void captured(BufferedImage image)
	{
		mode = CaptureMode.NONE;
		if (image != null)
		{
			save(image);
			afterCapture();
		}
	}

	/** Frame listener: runs on the client thread. */
	private void onFrame(Image image, boolean cropToViewport)
	{
		Rectangle crop = null;
		if (cropToViewport)
		{
			// Fixed mode: outside the viewport is only the (now cleared) interface frame
			Rectangle viewport = new Rectangle(client.getViewportXOffset(), client.getViewportYOffset(),
				client.getViewportWidth(), client.getViewportHeight());
			crop = Frames.scaleToImage(viewport, client.getCanvasWidth(), client.getCanvasHeight(),
				image.getWidth(null), image.getHeight(null));
		}

		final Rectangle region = crop;
		executor.submit(() ->
		{
			BufferedImage full = ImageUtil.bufferedImageFromImage(image);
			BufferedImage out = region == null || region.isEmpty() || region.equals(new Rectangle(0, 0, full.getWidth(), full.getHeight()))
				? full
				: full.getSubimage(region.x, region.y, region.width, region.height);
			save(out);
		});

		// The frame is already captured: flash from the next frame on
		afterCapture();
	}

	/** Client thread, once the frame is captured. */
	private void afterCapture()
	{
		if (config.cameraFlash())
		{
			flashOverlay.flash();
		}
		CaptureSound sound = config.captureSound();
		// Follows the game's master and sound effect volumes: silent when either is muted.
		// playSoundEffect with an explicit volume bypasses the master volume, so apply it here.
		int master = client.getVarpValue(VarPlayerID.OPTION_MASTER_VOLUME); // 0-100, 0 when muted
		int effects = client.getPreferences().getSoundEffectVolume();
		int volume = CaptureSound.scaledVolume(effects, master, config.captureSoundVolume());
		if (sound != CaptureSound.NONE && volume > 0)
		{
			client.playSoundEffect(sound.getSoundId(), volume);
		}
	}

	private void save(BufferedImage image)
	{
		pendingSaves.add(image);
		// ImageCapture writes to RuneLite's screenshot folder; keep disk IO off the client thread
		executor.submit(() ->
		{
			imageCapture.saveScreenshot(image, FILE_NAME, null, false, false);
			// No ScreenshotTaken follows a failed or prevented save
			pendingSaves.remove(image);
		});
	}

	@Subscribe
	public void onScreenshotTaken(ScreenshotTaken event)
	{
		if (!pendingSaves.remove(event.getScreenshot()) || !config.chatMessage())
		{
			return;
		}
		chatMessageManager.queue(QueuedMessage.builder()
			.type(ChatMessageType.GAMEMESSAGE)
			.runeLiteFormattedMessage("Clean screenshot saved to " + event.getPath())
			.build());
	}

	@Provides
	CleanScreenshotConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(CleanScreenshotConfig.class);
	}
}
