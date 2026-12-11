package com.cleanscreenshot;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/** Mounts a photo in a Polaroid-style print: an even paper border, wider at the bottom, with a caption. */
final class PolaroidFrame
{
	static final Color PAPER = new Color(250, 248, 242);
	static final Color INK = new Color(48, 44, 52);
	/** Side and top border, as a share of the photo's shorter side. */
	static final float BORDER = 0.055f;
	/** The bottom border is this many times the side border, like a real instant print. */
	static final float BOTTOM = 3.6f;

	private PolaroidFrame()
	{
	}

	static int border(int width, int height)
	{
		return Math.max(4, Math.round(Math.min(width, height) * BORDER));
	}

	static BufferedImage frame(BufferedImage photo, String caption, Font font)
	{
		int w = photo.getWidth();
		int h = photo.getHeight();
		int side = border(w, h);
		int bottom = Math.round(side * BOTTOM);

		BufferedImage out = new BufferedImage(w + 2 * side, h + side + bottom, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = out.createGraphics();
		g.setColor(PAPER);
		g.fillRect(0, 0, out.getWidth(), out.getHeight());
		// A faint edge where the picture meets the paper
		g.setColor(new Color(0, 0, 0, 36));
		g.drawRect(side - 1, side - 1, w + 1, h + 1);
		g.drawImage(photo, side, side, null);

		if (caption != null && !caption.trim().isEmpty() && font != null)
		{
			drawCaption(g, caption.trim(), font, side, side + h, w, bottom);
		}
		g.dispose();
		return out;
	}

	private static void drawCaption(Graphics2D g, String caption, Font font, int left, int top, int width, int height)
	{
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		float size = Math.max(8f, height * 0.32f);
		Font f = font.deriveFont(size);
		FontMetrics fm = g.getFontMetrics(f);
		// Shrink long captions until they fit the print
		while (fm.stringWidth(caption) > width * 0.92f && size > 8f)
		{
			size *= 0.9f;
			f = font.deriveFont(size);
			fm = g.getFontMetrics(f);
		}
		g.setFont(f);
		g.setColor(INK);
		int x = left + (width - fm.stringWidth(caption)) / 2;
		int y = top + (height + fm.getAscent() - fm.getDescent()) / 2;
		g.drawString(caption, x, y);
	}
}
