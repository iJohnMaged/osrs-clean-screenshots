package com.cleanscreenshot;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertSame;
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
		return new PhotoStyle(filter, strength, vignette, polaroid, PhotoShape.SQUARE, "", null, 1);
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
		BufferedImage a = PhotoDeveloper.develop(raw, new PhotoStyle(PhotoFilter.VINTAGE, 100, false, false, PhotoShape.ORIGINAL, "", null, 1));
		BufferedImage b = PhotoDeveloper.develop(raw, new PhotoStyle(PhotoFilter.VINTAGE, 100, false, false, PhotoShape.ORIGINAL, "", null, 2));
		int[] pa = a.getRGB(0, 0, 16, 16, null, 0, 16);
		int[] pb = b.getRGB(0, 0, 16, 16, null, 0, 16);
		assertNotEquals(java.util.Arrays.toString(pa), java.util.Arrays.toString(pb));
	}
}
