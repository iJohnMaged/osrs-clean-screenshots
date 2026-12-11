package com.cleanscreenshot;

import static org.junit.Assert.assertEquals;
import java.awt.image.BufferedImage;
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
		assertEquals(120, PreviewOverlay.cardWidth(500));
		assertEquals(200, PreviewOverlay.cardWidth(1200));
		assertEquals(220, PreviewOverlay.cardWidth(3840));
	}

	@Test
	public void thumbnailKeepsTheAspectRatio()
	{
		BufferedImage thumb = PreviewOverlay.thumbnail(new BufferedImage(1920, 1080, BufferedImage.TYPE_INT_RGB), 200);
		assertEquals(200, thumb.getWidth());
		assertEquals(113, thumb.getHeight());
		BufferedImage small = PreviewOverlay.thumbnail(new BufferedImage(100, 50, BufferedImage.TYPE_INT_RGB), 200);
		assertEquals(100, small.getWidth());
	}
}
