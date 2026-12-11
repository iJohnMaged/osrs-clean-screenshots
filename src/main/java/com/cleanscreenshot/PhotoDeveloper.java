package com.cleanscreenshot;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;

/** Turns a captured frame into the saved photo: crop, filter, grain, vignette, then the Polaroid frame. */
final class PhotoDeveloper
{
	private PhotoDeveloper()
	{
	}

	/** The styled photo; the captured image itself when the style is plain. Never changes the input. */
	static BufferedImage develop(BufferedImage raw, PhotoStyle style)
	{
		if (style.isPlain())
		{
			return raw;
		}

		Rectangle region = style.isPolaroid()
			? style.getShape().crop(raw.getWidth(), raw.getHeight())
			: new Rectangle(0, 0, raw.getWidth(), raw.getHeight());
		BufferedImage img = PhotoEffects.copyRgb(raw, region);
		int w = img.getWidth();
		int h = img.getHeight();
		int[] pixels = img.getRGB(0, 0, w, h, null, 0, w);

		PhotoEffects.filter(pixels, style.getFilter(), style.getStrength());
		if (style.getFilter() == PhotoFilter.VINTAGE)
		{
			float grain = PhotoEffects.VINTAGE_GRAIN * PhotoEffects.clampPercent(style.getStrength()) / 100f;
			PhotoEffects.grain(pixels, grain, style.getGrainSeed());
		}
		if (style.isVignette())
		{
			PhotoEffects.vignette(pixels, w, h, PhotoEffects.VIGNETTE_STRENGTH);
		}
		img.setRGB(0, 0, w, h, pixels, 0, w);

		return style.isPolaroid() ? PolaroidFrame.frame(img, style.getCaption(), style.getCaptionFont()) : img;
	}
}
