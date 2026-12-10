package com.cleanscreenshot;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class CaptureSoundTest
{
	@Test
	public void volumeIsAShareOfTheGameVolumes()
	{
		assertEquals(127, CaptureSound.scaledVolume(127, 100, 100));
		assertEquals(64, CaptureSound.scaledVolume(127, 100, 50));
		assertEquals(32, CaptureSound.scaledVolume(127, 50, 50));
		assertEquals(32, CaptureSound.scaledVolume(64, 100, 50));
	}

	@Test
	public void mutedMasterOrEffectsMeansSilent()
	{
		assertEquals(0, CaptureSound.scaledVolume(127, 0, 100));
		assertEquals(0, CaptureSound.scaledVolume(0, 100, 100));
	}

	@Test
	public void inputsAreClamped()
	{
		assertEquals(0, CaptureSound.scaledVolume(127, 100, -10));
		assertEquals(127, CaptureSound.scaledVolume(500, 250, 250));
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
