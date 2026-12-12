package com.cleanscreenshot;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.Random;

/** Pixel effects for saved photos. Pure functions on 0xRRGGBB pixel arrays. */
final class PhotoEffects
{
	/** Film grain of the Vintage filter, in colour levels either way. */
	static final float VINTAGE_GRAIN = 9f;
	/** Film grain at 100% amount, in colour levels either way. */
	static final float FILM_GRAIN = 28f;
	/** How dark the vignette makes the corners: 0 none, 1 black. */
	static final float VIGNETTE_STRENGTH = 0.45f;

	private PhotoEffects()
	{
	}

	/** An opaque RGB copy of part of an image, so effects never touch the captured frame. */
	static BufferedImage copyRgb(BufferedImage src, Rectangle region)
	{
		BufferedImage out = new BufferedImage(region.width, region.height, BufferedImage.TYPE_INT_RGB);
		Graphics2D g = out.createGraphics();
		g.drawImage(src, -region.x, -region.y, null);
		g.dispose();
		return out;
	}

	/** Applies a filter, blended with the original by strength (0-100). */
	static void filter(int[] pixels, PhotoFilter filter, int strengthPercent)
	{
		float t = clampPercent(strengthPercent) / 100f;
		if (filter == PhotoFilter.NONE || t <= 0f)
		{
			return;
		}
		for (int i = 0; i < pixels.length; i++)
		{
			int from = pixels[i];
			int to = filter.apply(from);
			pixels[i] = t >= 1f ? to : blend(from, to, t);
		}
	}

	/** Monochrome noise of up to +-amount levels, the same for a given seed. */
	static void grain(int[] pixels, float amount, long seed)
	{
		if (amount <= 0f)
		{
			return;
		}
		Random random = new Random(seed);
		for (int i = 0; i < pixels.length; i++)
		{
			float n = (random.nextFloat() * 2f - 1f) * amount;
			int p = pixels[i];
			pixels[i] = PhotoFilter.pack(((p >> 16) & 0xff) + n, ((p >> 8) & 0xff) + n, (p & 0xff) + n);
		}
	}

	/** Darkens towards the corners; the middle of the picture is left as it is. */
	static void vignette(int[] pixels, int width, int height, float strength)
	{
		if (strength <= 0f)
		{
			return;
		}
		for (int y = 0; y < height; y++)
		{
			float dy = (y + 0.5f) / height * 2f - 1f;
			for (int x = 0; x < width; x++)
			{
				float dx = (x + 0.5f) / width * 2f - 1f;
				// 0 in the centre, 1 in the corners
				float d = (float) Math.sqrt((dx * dx + dy * dy) / 2f);
				float factor = 1f - strength * smoothstep(0.4f, 1f, d);
				if (factor < 1f)
				{
					int i = y * width + x;
					int p = pixels[i];
					pixels[i] = PhotoFilter.pack(((p >> 16) & 0xff) * factor, ((p >> 8) & 0xff) * factor, (p & 0xff) * factor);
				}
			}
		}
	}

	static int blend(int from, int to, float t)
	{
		return PhotoFilter.pack(
			lerp((from >> 16) & 0xff, (to >> 16) & 0xff, t),
			lerp((from >> 8) & 0xff, (to >> 8) & 0xff, t),
			lerp(from & 0xff, to & 0xff, t));
	}

	static int clampPercent(int percent)
	{
		return Math.max(0, Math.min(100, percent));
	}

	private static float lerp(int a, int b, float t)
	{
		return a + (b - a) * t;
	}

	private static float smoothstep(float edge0, float edge1, float x)
	{
		float t = Math.max(0f, Math.min(1f, (x - edge0) / (edge1 - edge0)));
		return t * t * (3f - 2f * t);
	}
}
