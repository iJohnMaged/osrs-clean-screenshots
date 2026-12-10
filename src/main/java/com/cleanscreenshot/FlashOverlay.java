package com.cleanscreenshot;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.util.concurrent.TimeUnit;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

/**
 * A camera flash: white over the whole client that fades out. Started only after the
 * screenshot has been taken, so it never appears in it, and it covers the frame where the
 * interface blinks.
 */
class FlashOverlay extends Overlay
{
	static final long DURATION_NANOS = TimeUnit.MILLISECONDS.toNanos(400);
	static final float PEAK_ALPHA = 0.85f;

	private final Client client;
	private final CleanScreenshotPlugin plugin;

	/** System.nanoTime() of the flash start, or -1 when idle. Client thread only. */
	private long start = -1;

	@Inject
	FlashOverlay(Client client, CleanScreenshotPlugin plugin)
	{
		this.client = client;
		this.plugin = plugin;
		setLayer(OverlayLayer.ALWAYS_ON_TOP);
		// Above every other overlay, tooltips included
		setPosition(OverlayPosition.TOOLTIP);
		setPriority(-0.5f);
	}

	void flash()
	{
		start = System.nanoTime();
	}

	void reset()
	{
		start = -1;
	}

	@Override
	public Dimension render(Graphics2D g)
	{
		// Pause during a capture frame so a quick second screenshot never contains the flash
		if (start < 0 || plugin.getMode() != CaptureMode.NONE)
		{
			return null;
		}

		float alpha = alpha(System.nanoTime() - start, DURATION_NANOS);
		if (alpha <= 0f)
		{
			start = -1;
			return null;
		}

		g.setTransform(new AffineTransform());
		g.setClip(0, 0, client.getCanvasWidth(), client.getCanvasHeight());
		g.setColor(new Color(1f, 1f, 1f, alpha));
		g.fillRect(0, 0, client.getCanvasWidth(), client.getCanvasHeight());
		return null;
	}

	/** Bright at once, then an ease-out fade to nothing. */
	static float alpha(long elapsedNanos, long durationNanos)
	{
		if (elapsedNanos < 0 || elapsedNanos >= durationNanos)
		{
			return 0f;
		}
		float remaining = 1f - (float) elapsedNanos / durationNanos;
		return PEAK_ALPHA * remaining * remaining;
	}
}
