package com.cleanscreenshot;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.runelite.api.gameval.SoundEffectID;

/**
 * Game sound effects to play on capture. They play only on this client: nothing is sent
 * to the server.
 */
@Getter
@RequiredArgsConstructor
public enum CaptureSound
{
	NONE("None", -1),
	// Short sounds only: game sounds can't be stopped or trimmed, so long ones linger
	SAFE_CLICK("Click", SoundEffectID.SAFECLICK),
	LIGHT_FLASH("Light flash", SoundEffectID.SLUG2_LIGHT_FLASH),
	CRYSTAL_CHIME("Crystal chime", SoundEffectID.ALTAR_CRYSTAL_CHIME_1),
	SNAP("Snap", SoundEffectID.SNAP);

	private final String label;
	private final int soundId;

	@Override
	public String toString()
	{
		return label;
	}

	/**
	 * Capture sound loudness on the client's 0-127 scale: the in-game sound effect volume
	 * (0-127), times the master volume (0-100), times the plugin's own percentage (0-100).
	 * Muting either game volume mutes this sound.
	 */
	static int scaledVolume(int effectsVolume, int masterPercent, int percent)
	{
		float effects = Math.max(0, Math.min(127, effectsVolume));
		return Math.round(effects * clamp(masterPercent) / 100f * clamp(percent) / 100f);
	}

	private static int clamp(int percent)
	{
		return Math.max(0, Math.min(100, percent));
	}
}
