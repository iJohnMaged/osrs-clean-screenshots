# Clean Screenshots

Press a hotkey (default **Ctrl+F9**) to save a screenshot of the game world without the
interface to RuneLite's screenshot folder. Works with the CPU renderer, GPU and 117 HD.

## Options

- **Keep UI** – include the interface (the hide options still apply).
- **Chat message** – print the saved file path in the chatbox.
- **Camera flash** – a short white flash after each shot. Never appears in the image.
- **Capture sound** – Click, Light flash, Crystal chime or Snap. Its volume is a share of your
  in-game master and sound effect volume, so muting either mutes it too.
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
