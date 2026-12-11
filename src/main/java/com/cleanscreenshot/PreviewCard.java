package com.cleanscreenshot;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

/**
 * The preview card, drawn once off the client thread: the scaled photo, tilted for Polaroids,
 * with smooth edges and a soft shadow. Overlays then only copy it to the screen.
 */
final class PreviewCard
{
	static final double TILT = Math.toRadians(-2.5);
	private static final int SHADOW_BLUR = 4;
	private static final int SHADOW_DX = 2;
	private static final int SHADOW_DY = 4;
	private static final int SHADOW_ALPHA = 120;
	/** Room around the card for the shadow and the tilted corners. */
	static final int PAD = SHADOW_BLUR * 3 + SHADOW_DY + 2;

	/** The card with its shadow, ARGB. */
	final BufferedImage image;
	/** The card's shape in Polaroid paper colour, for the develop effect; null when not a Polaroid. */
	final BufferedImage paper;
	/** Size of the card itself, without shadow or padding. */
	final int width;
	final int height;

	private PreviewCard(BufferedImage image, BufferedImage paper, int width, int height)
	{
		this.image = image;
		this.paper = paper;
		this.width = width;
		this.height = height;
	}

	static PreviewCard of(BufferedImage photo, int width, boolean polaroid)
	{
		BufferedImage thumb = thumbnail(photo, width);
		int w = thumb.getWidth();
		int h = thumb.getHeight();
		if (!polaroid)
		{
			// A thin white edge sets the photo apart from the game behind it
			Graphics2D g = thumb.createGraphics();
			g.setColor(new Color(255, 255, 255, 220));
			g.drawRect(0, 0, w - 1, h - 1);
			g.dispose();
		}
		double angle = polaroid ? TILT : 0;

		int cw = w + 2 * PAD;
		int ch = h + 2 * PAD;
		BufferedImage card = new BufferedImage(cw, ch, BufferedImage.TYPE_INT_ARGB);

		BufferedImage shadow = new BufferedImage(cw, ch, BufferedImage.TYPE_INT_ARGB);
		Graphics2D sg = smooth(shadow.createGraphics());
		sg.translate(cw / 2.0 + SHADOW_DX, ch / 2.0 + SHADOW_DY);
		sg.rotate(angle);
		sg.setColor(new Color(0, 0, 0, SHADOW_ALPHA));
		sg.fill(new java.awt.geom.Rectangle2D.Double(-w / 2.0, -h / 2.0, w, h));
		sg.dispose();
		blurAlpha(shadow, SHADOW_BLUR);

		Graphics2D g = smooth(card.createGraphics());
		g.drawImage(shadow, 0, 0, null);
		drawCentred(g, withClearEdge(thumb), cw, ch, angle);
		g.dispose();

		BufferedImage paper = null;
		if (polaroid)
		{
			BufferedImage blank = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
			Graphics2D bg = blank.createGraphics();
			bg.setColor(PolaroidFrame.PAPER);
			bg.fillRect(0, 0, w, h);
			bg.dispose();
			paper = new BufferedImage(cw, ch, BufferedImage.TYPE_INT_ARGB);
			Graphics2D pg = smooth(paper.createGraphics());
			drawCentred(pg, withClearEdge(blank), cw, ch, angle);
			pg.dispose();
		}
		return new PreviewCard(card, paper, w, h);
	}

	/** Draws the card and, while a Polaroid develops, paper over it. */
	void draw(Graphics2D g, int x, int y, float developWhite)
	{
		g.drawImage(image, x - PAD, y - PAD, null);
		if (paper != null && developWhite > 0f)
		{
			java.awt.Composite old = g.getComposite();
			g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.min(1f, developWhite)));
			g.drawImage(paper, x - PAD, y - PAD, null);
			g.setComposite(old);
		}
	}

	private static Graphics2D smooth(Graphics2D g)
	{
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
		g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION, RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY);
		return g;
	}

	/** Draws an image rotated about the middle of a cw x ch canvas. */
	private static void drawCentred(Graphics2D g, BufferedImage img, int cw, int ch, double angle)
	{
		AffineTransform t = new AffineTransform();
		t.translate(cw / 2.0, ch / 2.0);
		t.rotate(angle);
		t.translate(-img.getWidth() / 2.0, -img.getHeight() / 2.0);
		g.drawImage(img, t, null);
	}

	/**
	 * A copy with a 1px transparent border. Interpolation then blends the outermost pixels
	 * with transparency, which is what makes the tilted edges smooth instead of stair-stepped.
	 */
	private static BufferedImage withClearEdge(BufferedImage src)
	{
		BufferedImage out = new BufferedImage(src.getWidth() + 2, src.getHeight() + 2, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = out.createGraphics();
		g.drawImage(src, 1, 1, null);
		g.dispose();
		return out;
	}

	/** Three box blurs of the alpha channel: close to a Gaussian, for a soft shadow. */
	static void blurAlpha(BufferedImage img, int radius)
	{
		int w = img.getWidth();
		int h = img.getHeight();
		int[] px = img.getRGB(0, 0, w, h, null, 0, w);
		int[] a = new int[px.length];
		for (int i = 0; i < px.length; i++)
		{
			a[i] = px[i] >>> 24;
		}
		int[] tmp = new int[a.length];
		for (int pass = 0; pass < 3; pass++)
		{
			boxBlur(a, tmp, w, h, radius, true);
			boxBlur(tmp, a, w, h, radius, false);
		}
		for (int i = 0; i < px.length; i++)
		{
			px[i] = (a[i] << 24) | (px[i] & 0xffffff);
		}
		img.setRGB(0, 0, w, h, px, 0, w);
	}

	private static void boxBlur(int[] src, int[] dst, int w, int h, int r, boolean horizontal)
	{
		int lines = horizontal ? h : w;
		int len = horizontal ? w : h;
		int div = 2 * r + 1;
		for (int line = 0; line < lines; line++)
		{
			int sum = 0;
			for (int k = -r; k <= r; k++)
			{
				sum += at(src, w, horizontal, line, Math.max(0, Math.min(len - 1, k)));
			}
			for (int i = 0; i < len; i++)
			{
				int idx = horizontal ? line * w + i : i * w + line;
				dst[idx] = sum / div;
				int out = Math.max(0, i - r);
				int in = Math.min(len - 1, i + r + 1);
				sum += at(src, w, horizontal, line, in) - at(src, w, horizontal, line, out);
			}
		}
	}

	private static int at(int[] a, int w, boolean horizontal, int line, int i)
	{
		return horizontal ? a[line * w + i] : a[i * w + line];
	}

	/** A smooth downscale to the given width: halving in steps, then a bicubic last step. */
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
			g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, w == targetW
				? RenderingHints.VALUE_INTERPOLATION_BICUBIC : RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
			g.drawImage(img, 0, 0, w, h, null);
			g.dispose();
			img = step;
		}
		while (w != targetW || h != targetH);
		return img;
	}
}
