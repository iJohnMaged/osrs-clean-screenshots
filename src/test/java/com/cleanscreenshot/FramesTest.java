package com.cleanscreenshot;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import org.junit.Test;

public class FramesTest
{
	/** 4x3 buffer where each pixel's value encodes its position: 0xYYXX. */
	private static int[] buffer()
	{
		int[] px = new int[4 * 3];
		for (int y = 0; y < 3; y++)
		{
			for (int x = 0; x < 4; x++)
			{
				px[y * 4 + x] = (y << 8) | x;
			}
		}
		return px;
	}

	@Test
	public void copyRegionUsesBufferStrideAndOffset()
	{
		BufferedImage img = Frames.copyRegion(buffer(), 4, 3, new Rectangle(1, 1, 2, 2));
		assertEquals(2, img.getWidth());
		assertEquals(2, img.getHeight());
		assertEquals(0x0101, img.getRGB(0, 0) & 0xFFFFFF);
		assertEquals(0x0102, img.getRGB(1, 0) & 0xFFFFFF);
		assertEquals(0x0201, img.getRGB(0, 1) & 0xFFFFFF);
		assertEquals(0x0202, img.getRGB(1, 1) & 0xFFFFFF);
	}

	@Test
	public void copyRegionClampsToBuffer()
	{
		BufferedImage img = Frames.copyRegion(buffer(), 4, 3, new Rectangle(2, -5, 100, 100));
		assertEquals(2, img.getWidth());
		assertEquals(3, img.getHeight());
		assertEquals(0x0002, img.getRGB(0, 0) & 0xFFFFFF);
	}

	@Test
	public void copyRegionOutsideBufferIsNull()
	{
		assertNull(Frames.copyRegion(buffer(), 4, 3, new Rectangle(10, 10, 5, 5)));
	}

	@Test
	public void scaleToImageAppliesDpiScale()
	{
		// Fixed mode viewport (4,4 512x334) on a 765x503 canvas captured at 150% scaling
		Rectangle r = Frames.scaleToImage(new Rectangle(4, 4, 512, 334), 765, 503, 1148, 755);
		assertEquals(new Rectangle(6, 6, 768, 501), r);
	}

	@Test
	public void scaleToImageIdentityWhenSameSize()
	{
		Rectangle r = Frames.scaleToImage(new Rectangle(4, 4, 512, 334), 765, 503, 765, 503);
		assertEquals(new Rectangle(4, 4, 512, 334), r);
	}

	@Test
	public void scaleToImageWithoutCanvasKeepsWholeImage()
	{
		assertEquals(new Rectangle(0, 0, 100, 50), Frames.scaleToImage(new Rectangle(1, 1, 2, 2), 0, 0, 100, 50));
	}
}
