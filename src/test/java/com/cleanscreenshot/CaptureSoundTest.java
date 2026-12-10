package com.cleanscreenshot;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class CaptureSoundTest
{
	@Test
	public void volumeIsAShareOfTheGameVolume()
	{
		assertEquals(127, CaptureSound.scaledVolume(127, 100));
		assertEquals(64, CaptureSound.scaledVolume(127, 50));
		assertEquals(32, CaptureSound.scaledVolume(64, 50));
	}

	@Test
	public void mutedGameMeansSilent()
	{
		assertEquals(0, CaptureSound.scaledVolume(0, 100));
	}

	@Test
	public void percentIsClamped()
	{
		assertEquals(0, CaptureSound.scaledVolume(127, -10));
		assertEquals(127, CaptureSound.scaledVolume(127, 250));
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
