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

	/** Config volume 0-100 to the client's 0-127 sound effect scale. */
	static int clientVolume(int percent)
	{
		int clamped = Math.max(0, Math.min(100, percent));
		return Math.round(clamped * 127 / 100f);
	}
}
