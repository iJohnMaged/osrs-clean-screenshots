package com.cleanscreenshot;

import java.awt.Rectangle;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Shape of a Polaroid print. Public: RuneLite's config proxy reads it. */
@Getter
@RequiredArgsConstructor
public enum PhotoShape
{
	SQUARE("Square"),
	ORIGINAL("Original");

	private final String label;

	@Override
	public String toString()
	{
		return label;
	}

	/** The part of a width x height picture to keep, centred. */
	Rectangle crop(int width, int height)
	{
		if (this == SQUARE)
		{
			int side = Math.min(width, height);
			return new Rectangle((width - side) / 2, (height - side) / 2, side, side);
		}
		return new Rectangle(0, 0, width, height);
	}
}
