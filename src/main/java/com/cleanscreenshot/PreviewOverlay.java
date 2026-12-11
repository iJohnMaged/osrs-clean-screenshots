package com.cleanscreenshot;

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
 * A small copy of the last photo that slides into the top-left corner and out again.
 * Polaroids also "develop", fading in from white. Hidden on capture frames, so it is never
 * in a photo.
 */
class PreviewOverlay extends Overlay
{
	static final long SHOW_NANOS = TimeUnit.MILLISECONDS.toNanos(2800);
	static final long SLIDE_NANOS = TimeUnit.MILLISECONDS.toNanos(260);
	static final long DEVELOP_NANOS = TimeUnit.MILLISECONDS.toNanos(1500);
	private static final int MARGIN = 12;

	private final Client client;
	private final CleanScreenshotPlugin plugin;

	/** Handed over by the executor; picked up on the next frame. */
	private volatile PreviewCard pending;

	/** Client thread only. */
	private PreviewCard card;
	private long start;

	@Inject
	PreviewOverlay(Client client, CleanScreenshotPlugin plugin)
	{
		this.client = client;
		this.plugin = plugin;
		setLayer(OverlayLayer.ALWAYS_ON_TOP);
		setPosition(OverlayPosition.TOOLTIP);
		// Under the camera flash
		setPriority(-0.4f);
	}

	/** Any thread; build the card off the client thread with {@link PreviewCard#of}. */
	void show(PreviewCard next)
	{
		pending = next;
	}

	void reset()
	{
		pending = null;
		card = null;
	}

	@Override
	public Dimension render(Graphics2D g)
	{
		PreviewCard next = pending;
		if (next != null)
		{
			pending = null;
			card = next;
			start = System.nanoTime();
		}
		if (card == null || plugin.getMode() != CaptureMode.NONE)
		{
			return null;
		}

		long elapsed = System.nanoTime() - start;
		float shown = shown(elapsed);
		if (elapsed >= SHOW_NANOS)
		{
			card = null;
			return null;
		}

		int x = client.getViewportXOffset() + MARGIN - Math.round((1f - shown) * (card.width + PreviewCard.PAD + MARGIN));
		int y = client.getViewportYOffset() + MARGIN;

		g.setTransform(new AffineTransform());
		g.setClip(0, 0, client.getCanvasWidth(), client.getCanvasHeight());
		// Whole pixels: the card is already smooth, so it is copied as it is
		card.draw(g, x, y, developWhite(elapsed));
		return null;
	}

	/** How far the card is on screen: 0 hidden, 1 fully in. Slides in, holds, slides out. */
	static float shown(long elapsed)
	{
		if (elapsed < 0 || elapsed >= SHOW_NANOS)
		{
			return 0f;
		}
		if (elapsed < SLIDE_NANOS)
		{
			float t = 1f - (float) elapsed / SLIDE_NANOS;
			return 1f - t * t * t;
		}
		long left = SHOW_NANOS - elapsed;
		if (left < SLIDE_NANOS)
		{
			float t = (float) left / SLIDE_NANOS;
			return t * t;
		}
		return 1f;
	}

	/** White over a developing Polaroid: 1 at first, fading to 0. */
	static float developWhite(long elapsed)
	{
		if (elapsed <= 0)
		{
			return 1f;
		}
		if (elapsed >= DEVELOP_NANOS)
		{
			return 0f;
		}
		float t = 1f - (float) elapsed / DEVELOP_NANOS;
		return t * t;
	}

	/** Card width for a canvas: about a fifth of it, within sensible limits. */
	static int cardWidth(int canvasWidth)
	{
		return Math.max(160, Math.min(300, canvasWidth / 5));
	}
}
