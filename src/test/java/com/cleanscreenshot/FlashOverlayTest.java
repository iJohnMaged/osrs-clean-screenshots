package com.cleanscreenshot;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class FlashOverlayTest
{
	private static final long D = FlashOverlay.DURATION_NANOS;

	@Test
	public void startsAtPeak()
	{
		assertEquals(FlashOverlay.PEAK_ALPHA, FlashOverlay.alpha(0, D), 1e-6);
	}

	@Test
	public void fadesMonotonically()
	{
		float previous = FlashOverlay.alpha(0, D);
		for (int i = 1; i <= 10; i++)
		{
			float a = FlashOverlay.alpha(D * i / 10, D);
			assertTrue(a < previous);
			previous = a;
		}
	}

	@Test
	public void easesOutQuickly()
	{
		// Half way through, a quarter of the peak is left
		assertEquals(FlashOverlay.PEAK_ALPHA / 4, FlashOverlay.alpha(D / 2, D), 1e-6);
	}

	@Test
	public void goneAtTheEndAndOutsideTheWindow()
	{
		assertEquals(0f, FlashOverlay.alpha(D, D), 0f);
		assertEquals(0f, FlashOverlay.alpha(D * 5, D), 0f);
		assertEquals(0f, FlashOverlay.alpha(-1, D), 0f);
	}
}
