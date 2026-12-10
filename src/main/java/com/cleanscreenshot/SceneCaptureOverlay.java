package com.cleanscreenshot;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import javax.inject.Inject;
import net.runelite.api.BufferProvider;
import net.runelite.api.Client;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

/**
 * CPU renderer: runs right after the 3D scene is drawn and before any widgets, so the client's
 * pixel buffer holds exactly the clean scene. Copies it without drawing anything, so the UI
 * never visibly disappears.
 */
class SceneCaptureOverlay extends Overlay
{
	private final Client client;
	private final CleanScreenshotPlugin plugin;

	@Inject
	SceneCaptureOverlay(Client client, CleanScreenshotPlugin plugin)
	{
		this.client = client;
		this.plugin = plugin;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
		// Dynamic overlays draw in ascending priority: go before every other scene overlay
		setPriority(-1f);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (plugin.getMode() != CaptureMode.CPU_SCENE)
		{
			return null;
		}

		BufferProvider buffer = client.getBufferProvider();
		Rectangle viewport = new Rectangle(client.getViewportXOffset(), client.getViewportYOffset(),
			client.getViewportWidth(), client.getViewportHeight());
		BufferedImage image = Frames.copyRegion(buffer.getPixels(), buffer.getWidth(), buffer.getHeight(), viewport);
		plugin.captured(image);
		return null;
	}
}
