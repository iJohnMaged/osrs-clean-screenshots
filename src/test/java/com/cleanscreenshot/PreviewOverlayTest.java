package com.cleanscreenshot;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class PreviewOverlayTest
{
	@Test
	public void cardSlidesInHoldsAndSlidesOut()
	{
		assertEquals(0f, PreviewOverlay.shown(0), 0f);
		assertEquals(1f, PreviewOverlay.shown(PreviewOverlay.SLIDE_NANOS), 0f);
		assertEquals(1f, PreviewOverlay.shown(PreviewOverlay.SHOW_NANOS / 2), 0f);
		assertEquals(0f, PreviewOverlay.shown(PreviewOverlay.SHOW_NANOS), 0f);
	}

	@Test
	public void polaroidDevelopsFromWhite()
	{
		assertEquals(1f, PreviewOverlay.developWhite(0), 0f);
		assertEquals(0.25f, PreviewOverlay.developWhite(PreviewOverlay.DEVELOP_NANOS / 2), 0.001f);
		assertEquals(0f, PreviewOverlay.developWhite(PreviewOverlay.DEVELOP_NANOS), 0f);
	}

	@Test
	public void cardWidthStaysInLimits()
	{
		assertEquals(160, PreviewOverlay.cardWidth(500));
		assertEquals(240, PreviewOverlay.cardWidth(1200));
		assertEquals(300, PreviewOverlay.cardWidth(3840));
	}
}
