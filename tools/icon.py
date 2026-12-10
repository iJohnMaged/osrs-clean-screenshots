"""Clean Screenshots icon: an OSRS-style item sprite of a wooden box camera.

Native 48x48, hard pixels (no anti-aliasing), finished like OSRS item icons:
1px black outline plus a dark drop shadow. Usage: python icon.py out.png preview.png
"""
import math
import sys
from PIL import Image

N = 48
T = (0, 0, 0, 0)

# Palette
WOOD_HI = (150, 96, 52)
WOOD = (118, 72, 36)
WOOD_MID = (98, 58, 28)
WOOD_LO = (74, 42, 20)
GRAIN = (84, 50, 24)
BRASS_HI = (240, 208, 104)
BRASS = (201, 158, 52)
BRASS_LO = (138, 102, 26)
BRASS_DK = (96, 68, 16)
BARREL = (44, 36, 32)
BARREL_HI = (70, 60, 54)
GLASS_DK = (22, 52, 120)
GLASS = (50, 110, 214)
GLASS_HI = (110, 184, 255)
GLASS_CORE = (214, 244, 255)
WHITE = (255, 255, 255)
SPARK = (255, 228, 110)
SPARK_HI = (255, 250, 210)
OUTLINE = (0, 0, 0)
SHADOW = (40, 28, 24)

body = Image.new("RGBA", (N, N), T)
fx = Image.new("RGBA", (N, N), T)  # glow pixels: no outline
b = body.load()
f = fx.load()


def rect(img, x0, y0, x1, y1, c):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            img[x, y] = c + (255,)


def px(img, x, y, c):
    if 0 <= x < N and 0 <= y < N:
        img[x, y] = c + (255,)


# --- Flash pan on a rod (top right) ---
rect(b, 36, 11, 37, 15, BRASS_LO)
px(b, 36, 11, BRASS)
rect(b, 31, 9, 42, 10, BRASS)
rect(b, 31, 10, 42, 10, BRASS_LO)
rect(b, 32, 8, 41, 8, BRASS_DK)  # powder in the pan

# --- Viewfinder (top left) ---
rect(b, 8, 10, 18, 15, BRASS)
rect(b, 8, 10, 18, 10, BRASS_HI)
rect(b, 18, 11, 18, 15, BRASS_LO)
rect(b, 10, 11, 16, 13, BARREL)
px(b, 11, 11, GLASS_HI)
px(b, 12, 11, GLASS)

# --- Wooden body ---
rect(b, 4, 15, 43, 41, WOOD)
rect(b, 4, 15, 43, 16, WOOD_HI)      # top edge catches light
rect(b, 4, 17, 5, 41, WOOD_HI)       # left edge
rect(b, 41, 17, 43, 41, WOOD_MID)    # right side in shade
rect(b, 4, 39, 43, 41, WOOD_LO)      # bottom
# Wood grain: short streaks either side of the lens
for y, x0, x1 in ((21, 8, 12), (24, 6, 10), (31, 7, 11), (35, 9, 12),
                  (20, 36, 39), (26, 37, 39), (30, 36, 39), (35, 35, 38)):
    for x in range(x0, x1 + 1):
        px(b, x, y, GRAIN)
    px(b, x1 + 1, y + 1, GRAIN)

# Brass corner plates with rivets
for cx, cy in ((4, 15), (40, 15), (4, 38), (40, 38)):
    rect(b, cx, cy, cx + 3, cy + 3, BRASS)
    rect(b, cx, cy + 3, cx + 3, cy + 3, BRASS_LO)
    rect(b, cx + 3, cy, cx + 3, cy + 3, BRASS_LO)
    px(b, cx, cy, BRASS_HI)
    px(b, cx + 1, cy + 1, BRASS_DK)

# --- Lens, centre (23.5, 28.5) ---
LX, LY = 23.5, 28.5
for y in range(N):
    for x in range(N):
        d = math.hypot(x - LX, y - LY)
        lit = (x - LX) + (y - LY) < 0  # top-left half faces the light
        if d <= 2.6:
            px(b, x, y, GLASS_CORE)
        elif d <= 4.6:
            px(b, x, y, GLASS_HI)
        elif d <= 6.6:
            px(b, x, y, GLASS)
        elif d <= 7.6:
            px(b, x, y, GLASS_DK)
        elif d <= 8.8:
            px(b, x, y, BARREL_HI if lit else BARREL)
        elif d <= 10.6:
            px(b, x, y, BRASS_HI if lit and d > 9.8 else (BRASS if lit else BRASS_LO))
        elif d <= 11.6:
            px(b, x, y, BRASS_DK)

# Glass glint
for x, y in ((19, 24), (20, 24), (19, 25), (20, 23)):
    px(b, x, y, WHITE)
px(b, 27, 33, GLASS_HI)

# --- OSRS item finish: 1px black outline, then a drop shadow ---
src = body.copy().load()


def opaque(x, y):
    return 0 <= x < N and 0 <= y < N and src[x, y][3] > 0


for y in range(N):
    for x in range(N):
        if not opaque(x, y) and any(opaque(x + dx, y + dy) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
            b[x, y] = OUTLINE + (255,)
src = body.copy().load()
for y in range(N):
    for x in range(N):
        if not opaque(x, y) and opaque(x - 1, y - 1):
            b[x, y] = SHADOW + (255,)

# --- Magic flash burst over the pan (no outline: it glows) ---
SX, SY = 36, 4
for i in range(1, 4):
    c = SPARK if i < 3 else (255, 190, 60)
    for dx, dy in ((i, 0), (-i, 0), (0, i), (0, -i)):
        px(f, SX + dx, SY + dy, c)
px(f, SX, SY, SPARK_HI)
for dx, dy in ((1, 1), (-1, -1), (1, -1), (-1, 1)):
    px(f, SX + dx, SY + dy, SPARK_HI)
for x, y in ((29, 5), (43, 6), (31, 1), (42, 2)):
    px(f, x, y, SPARK)

icon = Image.alpha_composite(body, fx)
icon.save(sys.argv[1], optimize=True)
icon.resize((N * 8, N * 8), Image.NEAREST).save(sys.argv[2])
