package com.cleanscreenshot;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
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
	private static final double TILT = Math.toRadians(-2.5);

	private final Client client;
	private final CleanScreenshotPlugin plugin;

	/** Handed over by the executor; picked up on the next frame. */
	private volatile Card pending;

	/** Client thread only. */
	private Card card;
	private long start;

	private static final class Card
	{
		final BufferedImage image;
		final boolean polaroid;

		Card(BufferedImage image, boolean polaroid)
		{
			this.image = image;
			this.polaroid = polaroid;
		}
	}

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

	/** Any thread. */
	void show(BufferedImage thumbnail, boolean polaroid)
	{
		pending = new Card(thumbnail, polaroid);
	}

	void reset()
	{
		pending = null;
		card = null;
	}

	@Override
	public Dimension render(Graphics2D g)
	{
		Card next = pending;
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

		BufferedImage img = card.image;
		int w = img.getWidth();
		int h = img.getHeight();
		int x = client.getViewportXOffset() + MARGIN - Math.round((1f - shown) * (w + 2 * MARGIN));
		int y = client.getViewportYOffset() + MARGIN;

		g.setTransform(new AffineTransform());
		g.setClip(0, 0, client.getCanvasWidth(), client.getCanvasHeight());
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		if (card.polaroid)
		{
			g.rotate(TILT, x + w / 2.0, y + h / 2.0);
		}

		g.setColor(new Color(0, 0, 0, 80));
		g.fillRect(x + 3, y + 4, w, h);
		g.drawImage(img, x, y, null);
		if (card.polaroid)
		{
			float white = developWhite(elapsed);
			if (white > 0f)
			{
				Color p = PolaroidFrame.PAPER;
				g.setColor(new Color(p.getRed(), p.getGreen(), p.getBlue(), Math.round(white * 255)));
				g.fillRect(x, y, w, h);
			}
		}
		else
		{
			g.setColor(new Color(255, 255, 255, 220));
			g.drawRect(x, y, w - 1, h - 1);
		}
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

	/** Card width for a canvas: about a sixth of it, within sensible limits. */
	static int cardWidth(int canvasWidth)
	{
		return Math.max(120, Math.min(220, canvasWidth / 6));
	}

	/** A smooth downscale to the given width, halving in steps so large photos stay sharp. */
	static BufferedImage thumbnail(BufferedImage src, int width)
	{
		BufferedImage img = src;
		int targetW = Math.max(1, Math.min(width, src.getWidth()));
		int targetH = Math.max(1, Math.round((float) src.getHeight() * targetW / src.getWidth()));
		int w = img.getWidth();
		int h = img.getHeight();
		do
		{
			w = Math.max(targetW, w / 2);
			h = Math.max(targetH, h / 2);
			BufferedImage step = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
			Graphics2D g = step.createGraphics();
			g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			g.drawImage(img, 0, 0, w, h, null);
			g.dispose();
			img = step;
		}
		while (w != targetW || h != targetH);
		return img;
	}
}
