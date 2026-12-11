package com.cleanscreenshot;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import java.awt.Font;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.time.LocalDate;
import org.junit.Test;

public class PolaroidTest
{
	private static final Font FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
	private static final int PAPER = PolaroidFrame.PAPER.getRGB() & 0xffffff;

	private static BufferedImage photo(int w, int h, int rgb)
	{
		BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
		for (int y = 0; y < h; y++)
		{
			for (int x = 0; x < w; x++)
			{
				img.setRGB(x, y, rgb);
			}
		}
		return img;
	}

	private static boolean hasInk(BufferedImage img, int top)
	{
		for (int y = top; y < img.getHeight(); y++)
		{
			for (int x = 0; x < img.getWidth(); x++)
			{
				if ((img.getRGB(x, y) & 0xffffff) != PAPER)
				{
					return true;
				}
			}
		}
		return false;
	}

	@Test
	public void squareCropTakesTheMiddle()
	{
		assertEquals(new Rectangle(50, 0, 100, 100), PhotoShape.SQUARE.crop(200, 100));
		assertEquals(new Rectangle(0, 25, 80, 80), PhotoShape.SQUARE.crop(80, 130));
		assertEquals(new Rectangle(0, 0, 200, 100), PhotoShape.ORIGINAL.crop(200, 100));
	}

	@Test
	public void frameHasEvenSidesAndAWideBottom()
	{
		BufferedImage out = PolaroidFrame.frame(photo(200, 200, 0x204060), "", FONT);
		int side = PolaroidFrame.border(200, 200);
		int bottom = out.getHeight() - 200 - side;
		assertEquals(200 + 2 * side, out.getWidth());
		assertTrue(bottom > 3 * side);
		assertEquals(PAPER, out.getRGB(1, 1) & 0xffffff);
		assertEquals(0x204060, out.getRGB(side + 100, side + 100) & 0xffffff);
		assertTrue("blank caption leaves clean paper", !hasInk(out, side + 201));
	}

	@Test
	public void captionIsWrittenInTheBottomBorder()
	{
		BufferedImage out = PolaroidFrame.frame(photo(200, 200, 0x204060), "Lumbridge", FONT);
		assertTrue(hasInk(out, PolaroidFrame.border(200, 200) + 201));
	}

	@Test
	public void captionModes()
	{
		LocalDate day = LocalDate.of(2026, 12, 11);
		assertEquals("", CaptionMode.NONE.text(day, "hi"));
		assertEquals("11 Dec 2026", CaptionMode.DATE.text(day, "hi"));
		assertEquals("Zulrah KC 500", CaptionMode.CUSTOM.text(day, "  Zulrah KC 500 "));
		assertEquals("Zulrah - 11 Dec 2026", CaptionMode.DATE_AND_CUSTOM.text(day, "Zulrah"));
		assertEquals("11 Dec 2026", CaptionMode.DATE_AND_CUSTOM.text(day, " "));
		assertEquals(CaptionMode.MAX_TEXT_LENGTH, CaptionMode.CUSTOM.text(day, new String(new char[100]).replace('\0', 'a')).length());
	}
}
