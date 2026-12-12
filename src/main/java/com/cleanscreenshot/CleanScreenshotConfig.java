package com.cleanscreenshot;

import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Keybind;
import net.runelite.client.config.Range;
import net.runelite.client.config.Units;

@ConfigGroup(CleanScreenshotConfig.GROUP)
public interface CleanScreenshotConfig extends Config
{
	String GROUP = "cleanscreenshot";

	@ConfigSection(
		name = "Hide during capture",
		description = "Choose what to leave out of the screenshot. Hidden things vanish only for the one captured frame, then reappear.",
		position = 10
	)
	String hideSection = "hide";

	@ConfigSection(
		name = "Photo style",
		description = "Filters and a Polaroid frame for saved photos. Only the saved file changes; the game looks the same.",
		position = 20
	)
	String styleSection = "style";

	@ConfigItem(
		keyName = "hotkey",
		name = "Hotkey",
		description = "Key combination that takes a photo without the interface. Default: Ctrl+F9. Click the box, then press the keys you want.",
		position = 0
	)
	default Keybind hotkey()
	{
		return new Keybind(KeyEvent.VK_F9, InputEvent.CTRL_DOWN_MASK);
	}

	@ConfigItem(
		keyName = "keepUi",
		name = "Keep UI",
		description = "On: the screenshot includes the game interface and plugin overlays. Off (default): only the game world is saved. The hide options apply either way.",
		position = 1
	)
	default boolean keepUi()
	{
		return false;
	}

	@ConfigItem(
		keyName = "chatMessage",
		name = "Chat message",
		description = "Show where the screenshot was saved as a chat message. Only you see it.",
		position = 2
	)
	default boolean chatMessage()
	{
		return true;
	}

	@ConfigItem(
		keyName = "cameraFlash",
		name = "Camera flash",
		description = "Briefly flash the screen white after each screenshot, like a camera flash. The flash is never in the saved image. Turn off if bright flashes bother you.",
		position = 3
	)
	default boolean cameraFlash()
	{
		return true;
	}

	@ConfigItem(
		keyName = "captureSound",
		name = "Capture sound",
		description = "Short game sound played when a screenshot is taken. Only you hear it. Choose None for silence.",
		position = 4
	)
	default CaptureSound captureSound()
	{
		return CaptureSound.SAFE_CLICK;
	}

	@Range(max = 100)
	@Units(Units.PERCENT)
	@ConfigItem(
		keyName = "captureSoundVolume",
		name = "Sound volume",
		description = "Loudness of the capture sound as a percentage of your in-game volume. Muting the game's master or sound effect volume also mutes this sound.",
		position = 5
	)
	default int captureSoundVolume()
	{
		return 75;
	}

	@ConfigItem(
		keyName = "previewCard",
		name = "Preview card",
		description = "After each photo, show a small copy of it in the top-left corner for a few seconds. It is never in the saved photo.",
		position = 6
	)
	default boolean previewCard()
	{
		return true;
	}

	@ConfigItem(
		keyName = "hideOthers",
		name = "Other players",
		description = "Leave other players out of the screenshot.",
		section = hideSection,
		position = 11
	)
	default boolean hideOthers()
	{
		return false;
	}

	@ConfigItem(
		keyName = "hideLocalPlayer",
		name = "Own player",
		description = "Leave your own character out of the screenshot.",
		section = hideSection,
		position = 12
	)
	default boolean hideLocalPlayer()
	{
		return false;
	}

	@ConfigItem(
		keyName = "hideNpcs",
		name = "NPCs",
		description = "Leave NPCs out of the screenshot, including pets and followers.",
		section = hideSection,
		position = 13
	)
	default boolean hideNpcs()
	{
		return false;
	}

	@ConfigItem(
		keyName = "hideProjectiles",
		name = "Projectiles",
		description = "Leave arrows, spells and other projectiles in flight out of the screenshot.",
		section = hideSection,
		position = 14
	)
	default boolean hideProjectiles()
	{
		return false;
	}

	@ConfigItem(
		keyName = "hideAnimatedScenery",
		name = "Animated scenery",
		description = "Leave animated objects such as fires, campfires and torches out of the screenshot. Also hides other moving scenery like flags and portals. 117 HD lighting from these objects stays.",
		section = hideSection,
		position = 16
	)
	default boolean hideAnimatedScenery()
	{
		return false;
	}

	@ConfigItem(
		keyName = "hideGraphicsEffects",
		name = "Spell & effect graphics",
		description = "Leave short-lived effects such as smoke, spell splashes and teleport animations out of the screenshot.",
		section = hideSection,
		position = 17
	)
	default boolean hideGraphicsEffects()
	{
		return false;
	}

	@ConfigItem(
		keyName = "hideGroundItems",
		name = "Ground items",
		description = "Leave items lying on the ground out of the screenshot.",
		section = hideSection,
		position = 15
	)
	default boolean hideGroundItems()
	{
		return false;
	}

	@ConfigItem(
		keyName = "filter",
		name = "Filter",
		description = "Colour filter for saved photos: Sepia (warm brown), Black & white, Vintage (faded, warm, with film grain) or Vivid (richer colours).",
		section = styleSection,
		position = 21
	)
	default PhotoFilter filter()
	{
		return PhotoFilter.NONE;
	}

	@Range(max = 100)
	@Units(Units.PERCENT)
	@ConfigItem(
		keyName = "filterStrength",
		name = "Filter strength",
		description = "How strongly the filter is applied, from 0 (no change) to 100%.",
		section = styleSection,
		position = 22
	)
	default int filterStrength()
	{
		return 100;
	}

	@ConfigItem(
		keyName = "vignette",
		name = "Vignette",
		description = "Gently darken the edges and corners of the photo.",
		section = styleSection,
		position = 23
	)
	default boolean vignette()
	{
		return false;
	}

	@ConfigItem(
		keyName = "filmGrain",
		name = "Film grain",
		description = "Add film grain (fine noise) to saved photos.",
		section = styleSection,
		position = 24
	)
	default boolean filmGrain()
	{
		return false;
	}

	@Range(max = 100)
	@Units(Units.PERCENT)
	@ConfigItem(
		keyName = "grainAmount",
		name = "Grain amount",
		description = "How strong the film grain is, from 0 (none) to 100%.",
		section = styleSection,
		position = 25
	)
	default int grainAmount()
	{
		return 50;
	}

	@ConfigItem(
		keyName = "polaroid",
		name = "Polaroid frame",
		description = "Save the photo as an instant print: a white paper border, wider at the bottom, with an optional caption.",
		section = styleSection,
		position = 26
	)
	default boolean polaroid()
	{
		return false;
	}

	@ConfigItem(
		keyName = "polaroidShape",
		name = "Polaroid shape",
		description = "Square crops the middle of the picture, like a classic instant photo. Original keeps the whole picture.",
		section = styleSection,
		position = 27
	)
	default PhotoShape polaroidShape()
	{
		return PhotoShape.SQUARE;
	}

	@ConfigItem(
		keyName = "caption",
		name = "Caption",
		description = "What to write under a Polaroid photo: the date, your own text, both, or nothing.",
		section = styleSection,
		position = 28
	)
	default CaptionMode caption()
	{
		return CaptionMode.DATE;
	}

	@ConfigItem(
		keyName = "captionText",
		name = "Caption text",
		description = "Your own caption, used when Caption is Custom text or Text and date. Up to 60 characters.",
		section = styleSection,
		position = 29
	)
	default String captionText()
	{
		return "";
	}

	@ConfigItem(
		keyName = "keepOriginal",
		name = "Also save original",
		description = "When a filter, vignette or frame is used, also save the unedited photo next to the styled one.",
		section = styleSection,
		position = 30
	)
	default boolean keepOriginal()
	{
		return false;
	}
}
