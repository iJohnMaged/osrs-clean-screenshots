package com.cleanscreenshot;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import org.junit.Test;

public class PhotoEffectsTest
{
	private static int[] filled(int length, int rgb)
	{
		int[] pixels = new int[length];
		Arrays.fill(pixels, rgb);
		return pixels;
	}

	@Test
	public void zeroStrengthChangesNothing()
	{
		int[] pixels = filled(4, 0x808080);
		PhotoEffects.filter(pixels, PhotoFilter.SEPIA, 0);
		assertArrayEquals(filled(4, 0x808080), pixels);
	}

	@Test
	public void fullStrengthIsTheFilter()
	{
		int[] pixels = filled(2, 0x808080);
		PhotoEffects.filter(pixels, PhotoFilter.SEPIA, 100);
		assertEquals(PhotoFilter.SEPIA.apply(0x808080), pixels[0]);
	}

	@Test
	public void halfStrengthIsHalfway()
	{
		int[] pixels = {0x000000};
		PhotoEffects.filter(pixels, PhotoFilter.VINTAGE, 50);
		int full = PhotoFilter.VINTAGE.apply(0x000000);
		assertEquals(Math.round(((full >> 16) & 0xff) / 2f), (pixels[0] >> 16) & 0xff, 1);
	}

	@Test
	public void vignetteKeepsTheMiddleAndDarkensCorners()
	{
		int w = 41;
		int h = 21;
		int[] pixels = filled(w * h, 0xc8c8c8);
		PhotoEffects.vignette(pixels, w, h, PhotoEffects.VIGNETTE_STRENGTH);
		assertEquals(0xc8c8c8, pixels[(h / 2) * w + w / 2]);
		assertTrue((pixels[0] & 0xff) < 0xc8 * 0.7);
		assertTrue((pixels[w * h - 1] & 0xff) < 0xc8 * 0.7);
	}

	@Test
	public void grainIsRepeatableBoundedAndColourless()
	{
		int[] a = filled(500, 0x808080);
		int[] b = filled(500, 0x808080);
		PhotoEffects.grain(a, 9f, 42);
		PhotoEffects.grain(b, 9f, 42);
		assertArrayEquals(a, b);
		boolean changed = false;
		for (int p : a)
		{
			int r = (p >> 16) & 0xff;
			assertEquals(r, p & 0xff);
			assertTrue(Math.abs(r - 0x80) <= 9);
			changed |= r != 0x80;
		}
		assertTrue(changed);
	}

	@Test
	public void copyIsOpaqueAndIndependent()
	{
		BufferedImage src = new BufferedImage(4, 4, BufferedImage.TYPE_INT_ARGB);
		src.setRGB(2, 1, 0xff123456);
		BufferedImage copy = PhotoEffects.copyRgb(src, new Rectangle(1, 1, 2, 2));
		assertEquals(BufferedImage.TYPE_INT_RGB, copy.getType());
		assertEquals(0x123456, copy.getRGB(1, 0) & 0xffffff);
		copy.setRGB(1, 0, 0);
		assertEquals(0xff123456, src.getRGB(2, 1));
	}
}
