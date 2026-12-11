package com.cleanscreenshot;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** What is written under a Polaroid. Public: RuneLite's config proxy reads it. */
@Getter
@RequiredArgsConstructor
public enum CaptionMode
{
	NONE("None"),
	DATE("Date"),
	CUSTOM("Custom text"),
	DATE_AND_CUSTOM("Text and date");

	static final int MAX_TEXT_LENGTH = 60;
	private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);

	private final String label;

	@Override
	public String toString()
	{
		return label;
	}

	/** The caption to print, or an empty string for none. */
	String text(LocalDate date, String customText)
	{
		String custom = customText == null ? "" : customText.trim();
		if (custom.length() > MAX_TEXT_LENGTH)
		{
			custom = custom.substring(0, MAX_TEXT_LENGTH).trim();
		}
		String day = DATE_FORMAT.format(date);
		switch (this)
		{
			case DATE:
				return day;
			case CUSTOM:
				return custom;
			case DATE_AND_CUSTOM:
				return custom.isEmpty() ? day : custom + " - " + day;
			default:
				return "";
		}
	}
}
