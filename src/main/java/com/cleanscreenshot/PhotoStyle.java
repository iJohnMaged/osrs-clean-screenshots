package com.cleanscreenshot;

import java.awt.Font;
import lombok.Value;

/** How a photo is styled before it is saved. Taken from the config when the shot is taken. */
@Value
class PhotoStyle
{
	static final PhotoStyle PLAIN = new PhotoStyle(PhotoFilter.NONE, 100, false, 0, false, PhotoShape.ORIGINAL, "", null, 0);

	PhotoFilter filter;
	int strength;
	boolean vignette;
	/** Film grain amount, 0 (off) to 100. */
	int grain;
	boolean polaroid;
	PhotoShape shape;
	String caption;
	Font captionFont;
	long grainSeed;

	/** True when the photo is saved exactly as captured. */
	boolean isPlain()
	{
		return (filter == PhotoFilter.NONE || strength <= 0) && !vignette && grain <= 0 && !polaroid;
	}
}
