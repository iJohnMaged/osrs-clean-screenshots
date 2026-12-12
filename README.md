# Photo Mode

Press a hotkey (default **Ctrl+F9**) to save a screenshot of the game world without the
interface to RuneLite's screenshot folder. Optionally hide players, NPCs and effects, and
style the photo with filters, film grain, a vignette or a Polaroid frame. Works with the
CPU renderer, GPU and 117 HD.

## New in 1.0.1

- **Filters** – Sepia, Black & white, Vintage and Vivid, with a strength slider.
- **Film grain** – fine film-style noise, with an amount slider.
- **Vignette** – gently darkens the edges and corners.
- **Polaroid frame** – square or uncropped print with a paper border and a caption
  (the date, your own text, or both).
- **Preview card** – a small copy of each photo slides into the corner after the shot.
- **Also save original** – keep the unedited photo next to the styled one.

## Options

- **Keep UI** – include the interface (the hide options still apply).
- **Chat message** – print the saved file path in the chatbox.
- **Camera flash** – a short white flash after each shot. Never appears in the image.
- **Capture sound** – Click, Light flash, Crystal chime or Snap. Its volume is a share of your
  in-game master and sound effect volume, so muting either mutes it too.
- **Preview card** – a small copy of each photo slides into the top-left corner for a few
  seconds. Never in the photo itself.
- **Photo style** (changes the saved file only, never the game view):
  - **Filter** – None, Sepia, Black & white, Vintage (faded and warm, with its own grain)
    or Vivid. **Filter strength** blends it with the original, 0–100%.
  - **Film grain** – add film grain. **Grain amount** sets how strong it is, 0–100%.
  - **Vignette** – darken the edges and corners.
  - **Polaroid frame** – a paper border; **Polaroid shape** picks a square crop or the
    original aspect, and **Caption** prints the date, your own **Caption text**, both, or nothing.
  - **Also save original** – also save the unedited photo.
- **Hide during capture** – other players, own player, NPCs, projectiles, ground items,
  animated scenery (fires, torches, flags...) and spell/effect graphics. These are hidden
  for the single captured frame only.

## How it works

With the CPU renderer the scene is copied straight after it is drawn and before any
interface, so nothing flickers. GPU renderers only expose the finished frame, so the
interface layer is cleared for one frame and that frame is saved; the camera flash covers
it. Screenshots are lossless PNGs at the game's full render resolution.

117 HD's own lighting from hidden objects (e.g. the glow of a fire) stays; turn off
117 HD's *Object lights* for fully light-free shots.

## Icon

`icon.png` is drawn by `tools/icon.py` (Pillow):

```
python tools/icon.py icon.png build/icon-preview.png
```
