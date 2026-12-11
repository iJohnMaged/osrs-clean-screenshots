package com.cleanscreenshot;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Colour filters for saved photos. Public: RuneLite's config proxy reads it. */
@Getter
@RequiredArgsConstructor
public enum PhotoFilter
{
	NONE("None"),
	SEPIA("Sepia"),
	BLACK_AND_WHITE("Black & white"),
	VINTAGE("Vintage"),
	VIVID("Vivid");

	private final String label;

	@Override
	public String toString()
	{
		return label;
	}

	/** The fully filtered colour of one pixel, as 0xRRGGBB. */
	int apply(int rgb)
	{
		int r = (rgb >> 16) & 0xff;
		int g = (rgb >> 8) & 0xff;
		int b = rgb & 0xff;
		float lum = 0.299f * r + 0.587f * g + 0.114f * b;

		switch (this)
		{
			case SEPIA:
				return pack(
					0.393f * r + 0.769f * g + 0.189f * b,
					0.349f * r + 0.686f * g + 0.168f * b,
					0.272f * r + 0.534f * g + 0.131f * b);
			case BLACK_AND_WHITE:
			{
				float v = contrast(lum, 1.25f);
				return pack(v, v, v);
			}
			case VINTAGE:
				// Partly desaturated and warm, with lifted blacks and softened whites, like faded film
				return pack(
					30 + saturate(r, lum, 0.7f) * 0.86f,
					22 + saturate(g, lum, 0.7f) * 0.84f,
					16 + saturate(b, lum, 0.7f) * 0.76f);
			case VIVID:
				return pack(
					contrast(saturate(r, lum, 1.35f), 1.08f),
					contrast(saturate(g, lum, 1.35f), 1.08f),
					contrast(saturate(b, lum, 1.35f), 1.08f));
			default:
				return rgb & 0xffffff;
		}
	}

	private static float saturate(int channel, float lum, float amount)
	{
		return lum + (channel - lum) * amount;
	}

	private static float contrast(float value, float amount)
	{
		return (value - 128) * amount + 128;
	}

	static int pack(float r, float g, float b)
	{
		return clamp(r) << 16 | clamp(g) << 8 | clamp(b);
	}

	static int clamp(float v)
	{
		return Math.max(0, Math.min(255, Math.round(v)));
	}
}
