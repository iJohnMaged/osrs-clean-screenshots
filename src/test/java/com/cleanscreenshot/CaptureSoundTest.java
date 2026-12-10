package com.cleanscreenshot;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class CaptureSoundTest
{
	@Test
	public void volumeMapsPercentToClientScale()
	{
		assertEquals(0, CaptureSound.clientVolume(0));
		assertEquals(64, CaptureSound.clientVolume(50));
		assertEquals(127, CaptureSound.clientVolume(100));
	}

	@Test
	public void volumeIsClamped()
	{
		assertEquals(0, CaptureSound.clientVolume(-10));
		assertEquals(127, CaptureSound.clientVolume(250));
	}

	@Test
	public void everySoundButNoneHasAnId()
	{
		for (CaptureSound s : CaptureSound.values())
		{
			assertTrue(s.name(), s == CaptureSound.NONE ? s.getSoundId() < 0 : s.getSoundId() > 0);
		}
	}
}
