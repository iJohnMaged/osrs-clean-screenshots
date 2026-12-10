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
}
