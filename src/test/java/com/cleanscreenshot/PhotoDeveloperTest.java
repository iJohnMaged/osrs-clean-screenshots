package com.cleanscreenshot;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import java.awt.image.BufferedImage;
import org.junit.Test;

public class PhotoDeveloperTest
{
	private static BufferedImage grey(int w, int h)
	{
		BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
		for (int y = 0; y < h; y++)
		{
			for (int x = 0; x < w; x++)
			{
				img.setRGB(x, y, 0x808080);
			}
		}
		return img;
	}

	private static PhotoStyle style(PhotoFilter filter, int strength, boolean vignette, boolean polaroid)
	{
		return new PhotoStyle(filter, strength, vignette, 0, polaroid, PhotoShape.SQUARE, "", null, 1);
	}

	@Test
	public void plainStyleSavesTheCapturedImage()
	{
		BufferedImage raw = grey(8, 4);
		assertSame(raw, PhotoDeveloper.develop(raw, PhotoStyle.PLAIN));
		assertSame(raw, PhotoDeveloper.develop(raw, style(PhotoFilter.SEPIA, 0, false, false)));
	}

	@Test
	public void filterChangesTheCopyNotTheCapture()
	{
		BufferedImage raw = grey(8, 4);
		BufferedImage out = PhotoDeveloper.develop(raw, style(PhotoFilter.SEPIA, 100, false, false));
		assertEquals(0x808080, raw.getRGB(3, 2) & 0xffffff);
		assertEquals(PhotoFilter.SEPIA.apply(0x808080), out.getRGB(3, 2) & 0xffffff);
		assertEquals(8, out.getWidth());
	}

	@Test
	public void polaroidIsSquareCroppedAndFramed()
	{
		BufferedImage out = PhotoDeveloper.develop(grey(300, 100), style(PhotoFilter.NONE, 100, false, true));
		int side = PolaroidFrame.border(100, 100);
		assertEquals(100 + 2 * side, out.getWidth());
	}

	@Test
	public void vintageGrainChangesWithTheSeed()
	{
		BufferedImage raw = grey(16, 16);
		BufferedImage a = PhotoDeveloper.develop(raw, new PhotoStyle(PhotoFilter.VINTAGE, 100, false, 0, false, PhotoShape.ORIGINAL, "", null, 1));
		BufferedImage b = PhotoDeveloper.develop(raw, new PhotoStyle(PhotoFilter.VINTAGE, 100, false, 0, false, PhotoShape.ORIGINAL, "", null, 2));
		int[] pa = a.getRGB(0, 0, 16, 16, null, 0, 16);
		int[] pb = b.getRGB(0, 0, 16, 16, null, 0, 16);
		assertNotEquals(java.util.Arrays.toString(pa), java.util.Arrays.toString(pb));
	}

	private static PhotoStyle grainy(PhotoFilter filter, int grain)
	{
		return new PhotoStyle(filter, 100, false, grain, false, PhotoShape.ORIGINAL, "", null, 7);
	}

	@Test
	public void filmGrainAloneStylesThePhoto()
	{
		BufferedImage raw = grey(16, 16);
		BufferedImage out = PhotoDeveloper.develop(raw, grainy(PhotoFilter.NONE, 50));
		assertNotSame(raw, out);
		int[] px = out.getRGB(0, 0, 16, 16, null, 0, 16);
		boolean changed = false;
		for (int p : px)
		{
			int r = (p >> 16) & 0xff;
			assertEquals(r, (p >> 8) & 0xff);
			assertEquals(r, p & 0xff);
			assertTrue(Math.abs(r - 0x80) <= PhotoEffects.FILM_GRAIN / 2 + 1);
			changed |= r != 0x80;
		}
		assertTrue(changed);
	}

	@Test
	public void zeroGrainIsPlain()
	{
		BufferedImage raw = grey(8, 8);
		assertSame(raw, PhotoDeveloper.develop(raw, grainy(PhotoFilter.NONE, 0)));
	}

	@Test
	public void grainAmountScalesAndAddsToVintage()
	{
		assertEquals(0f, PhotoDeveloper.grainAmount(grainy(PhotoFilter.NONE, 0)), 0f);
		assertEquals(PhotoEffects.FILM_GRAIN, PhotoDeveloper.grainAmount(grainy(PhotoFilter.NONE, 100)), 1e-4f);
		assertEquals(PhotoEffects.FILM_GRAIN / 2, PhotoDeveloper.grainAmount(grainy(PhotoFilter.SEPIA, 50)), 1e-4f);
		assertEquals(PhotoEffects.FILM_GRAIN + PhotoEffects.VINTAGE_GRAIN,
			PhotoDeveloper.grainAmount(grainy(PhotoFilter.VINTAGE, 100)), 1e-4f);
		assertEquals(PhotoEffects.FILM_GRAIN, PhotoDeveloper.grainAmount(grainy(PhotoFilter.NONE, 250)), 1e-4f);
	}
}
