package com.cleanscreenshot;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;

/**
 * Pure image helpers, kept apart from the client so they can be unit tested.
 */
final class Frames
{
	private Frames()
	{
	}

	/**
	 * Copies a region of an RGB pixel buffer (row stride = bufferWidth) into a new image.
	 * The region is clamped to the buffer.
	 */
	static BufferedImage copyRegion(int[] pixels, int bufferWidth, int bufferHeight, Rectangle region)
	{
		Rectangle r = region.intersection(new Rectangle(0, 0, bufferWidth, bufferHeight));
		if (r.isEmpty())
		{
			return null;
		}
		BufferedImage image = new BufferedImage(r.width, r.height, BufferedImage.TYPE_INT_RGB);
		image.setRGB(0, 0, r.width, r.height, pixels, r.y * bufferWidth + r.x, bufferWidth);
		return image;
	}

	/**
	 * Maps a rectangle in canvas coordinates onto an image of a different size (DPI scaling,
	 * stretched mode) and clamps it to the image bounds.
	 */
	static Rectangle scaleToImage(Rectangle canvasRegion, int canvasWidth, int canvasHeight, int imageWidth, int imageHeight)
	{
		if (canvasWidth <= 0 || canvasHeight <= 0)
		{
			return new Rectangle(0, 0, imageWidth, imageHeight);
		}
		double sx = (double) imageWidth / canvasWidth;
		double sy = (double) imageHeight / canvasHeight;
		int x = (int) Math.round(canvasRegion.x * sx);
		int y = (int) Math.round(canvasRegion.y * sy);
		int w = (int) Math.round(canvasRegion.width * sx);
		int h = (int) Math.round(canvasRegion.height * sy);
		return new Rectangle(x, y, w, h).intersection(new Rectangle(0, 0, imageWidth, imageHeight));
	}
}
