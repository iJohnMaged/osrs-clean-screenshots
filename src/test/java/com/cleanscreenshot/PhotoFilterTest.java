package com.cleanscreenshot;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class PhotoFilterTest
{
	private static int r(int rgb)
	{
		return (rgb >> 16) & 0xff;
	}

	private static int g(int rgb)
	{
		return (rgb >> 8) & 0xff;
	}

	private static int b(int rgb)
	{
		return rgb & 0xff;
	}

	@Test
	public void noneKeepsTheColour()
	{
		assertEquals(0x336699, PhotoFilter.NONE.apply(0x336699));
	}

	@Test
	public void sepiaTurnsGreyWarmBrown()
	{
		int out = PhotoFilter.SEPIA.apply(0x808080);
		assertTrue(r(out) > g(out) && g(out) > b(out));
	}

	@Test
	public void blackAndWhiteIsGreyWithMoreContrast()
	{
		int dark = PhotoFilter.BLACK_AND_WHITE.apply(0x404040);
		assertEquals(r(dark), g(dark));
		assertEquals(g(dark), b(dark));
		assertTrue(r(dark) < 0x40);

		int red = PhotoFilter.BLACK_AND_WHITE.apply(0xff0000);
		assertEquals(r(red), b(red));
	}

	@Test
	public void vintageFadesBlacksAndWhitesAndWarms()
	{
		int black = PhotoFilter.VINTAGE.apply(0x000000);
		int white = PhotoFilter.VINTAGE.apply(0xffffff);
		assertTrue(r(black) > 0);
		assertTrue(b(white) < 255);
		int grey = PhotoFilter.VINTAGE.apply(0x808080);
		assertTrue(r(grey) > b(grey));
	}

	@Test
	public void vividLeavesGreyAndBoostsColour()
	{
		assertEquals(0x808080, PhotoFilter.VIVID.apply(0x808080));
		int muted = 0x806060;
		int out = PhotoFilter.VIVID.apply(muted);
		assertTrue(r(out) - g(out) > r(muted) - g(muted));
	}

	@Test
	public void channelsAreClamped()
	{
		assertEquals(0xff00ff, PhotoFilter.pack(300, -20, 255.4f));
	}
}
