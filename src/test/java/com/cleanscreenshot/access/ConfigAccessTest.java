package com.cleanscreenshot.access;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import com.cleanscreenshot.CaptureSound;
import com.cleanscreenshot.CleanScreenshotConfig;
import org.junit.Test;

/**
 * RuneLite reads settings through a proxy that lives outside this plugin's package. A setting
 * whose type is not public then fails at runtime, mid-frame, with IllegalAccessError.
 * This test sits in another package on purpose: it only compiles while every setting type is
 * public, so a regression breaks the build instead of the game.
 */
public class ConfigAccessTest
{
	private final CleanScreenshotConfig config = new CleanScreenshotConfig()
	{
	};

	@Test
	public void settingsAreReadableFromOutsideThePackage()
	{
		CaptureSound sound = config.captureSound();
		assertEquals(CaptureSound.SAFE_CLICK, sound);
		assertEquals(75, config.captureSoundVolume());
		assertFalse(config.keepUi());
	}
}
