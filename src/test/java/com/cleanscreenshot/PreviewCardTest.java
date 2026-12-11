package com.cleanscreenshot;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import java.awt.image.BufferedImage;
import org.junit.Test;

public class PreviewCardTest
{
	private static BufferedImage photo(int w, int h)
	{
		BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
		for (int y = 0; y < h; y++)
		{
			for (int x = 0; x < w; x++)
			{
				img.setRGB(x, y, 0x3366aa);
			}
		}
		return img;
	}

	private static int alpha(BufferedImage img, int x, int y)
	{
		return img.getRGB(x, y) >>> 24;
	}

	@Test
	public void thumbnailKeepsTheAspectRatio()
	{
		BufferedImage thumb = PreviewCard.thumbnail(photo(1920, 1080), 300);
		assertEquals(300, thumb.getWidth());
		assertEquals(169, thumb.getHeight());
		assertEquals(100, PreviewCard.thumbnail(photo(100, 50), 300).getWidth());
	}

	@Test
	public void flatCardIsOpaqueInsideAndHasRoomForItsShadow()
	{
		PreviewCard card = PreviewCard.of(photo(400, 200), 200, false);
		assertEquals(200, card.width);
		assertEquals(200 + 2 * PreviewCard.PAD, card.image.getWidth());
		assertEquals(255, alpha(card.image, PreviewCard.PAD + 100, PreviewCard.PAD + 50));
		assertEquals(0x3366aa, card.image.getRGB(PreviewCard.PAD + 100, PreviewCard.PAD + 50) & 0xffffff);
		// The soft shadow shows below the card and fades out
		int below = alpha(card.image, PreviewCard.PAD + 100, PreviewCard.PAD + 100 + 3);
		assertTrue(below > 0 && below < 255);
		assertEquals(0, alpha(card.image, 0, 0));
		assertNull(card.paper);
	}

	@Test
	public void tiltedEdgesAreSmooth()
	{
		PreviewCard card = PreviewCard.of(photo(300, 300), 200, true);
		// Along the tilted top edge of the paper there are partly covered pixels, not just on/off
		int partial = 0;
		for (int x = 0; x < card.paper.getWidth(); x++)
		{
			for (int y = 0; y < card.paper.getHeight() / 2; y++)
			{
				int a = alpha(card.paper, x, y);
				if (a > 0 && a < 255)
				{
					partial++;
				}
			}
		}
		assertTrue("expected anti-aliased edge pixels, found " + partial, partial > 100);
	}

	@Test
	public void blurSpreadsAlpha()
	{
		BufferedImage img = new BufferedImage(21, 21, BufferedImage.TYPE_INT_ARGB);
		img.setRGB(10, 10, 0xff000000);
		PreviewCard.blurAlpha(img, 2);
		assertTrue(alpha(img, 10, 10) < 255);
		assertTrue(alpha(img, 12, 10) > 0);
	}
}
