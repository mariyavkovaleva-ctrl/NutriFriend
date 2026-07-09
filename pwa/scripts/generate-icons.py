#!/usr/bin/env python3
"""Генерация PNG-иконок для PWA."""
from PIL import Image, ImageDraw

BG = (15, 163, 107)  # #0FA36B
WHITE = (255, 255, 255)
LEAF = (207, 245, 228)

SIZES = [72, 96, 128, 144, 152, 180, 192, 384, 512]


def draw_icon(size, maskable=False):
    img = Image.new('RGBA', (size, size), BG + (255,))
    d = ImageDraw.Draw(img)
    pad = int(size * (0.12 if maskable else 0.08))
    cx, cy = size // 2, int(size * 0.52)
    r = size // 2 - pad

    # apple body
    d.ellipse([cx - r, cy - r, cx + r, cy + r * 0.95], fill=WHITE)
    # leaf
    lx, ly = cx + int(r * 0.15), cy - int(r * 0.95)
    d.ellipse([lx - r // 4, ly - r // 5, lx + r // 3, ly + r // 4], fill=LEAF)
    # stem
    d.line([(cx, cy - r), (cx + int(r * 0.2), cy - int(r * 1.15))], fill=(12, 143, 94), width=max(2, size // 40))
    return img


out = "/Users/sherry/Desktop/Cursor/ИИДиетолог/pwa/icons"
import os
os.makedirs(out, exist_ok=True)

for s in SIZES:
    name = f"icon-{s}.png" if s != 180 else "apple-touch-icon.png"
    draw_icon(s).save(os.path.join(out, name))

draw_icon(192, True).save(os.path.join(out, "icon-maskable-192.png"))
draw_icon(512, True).save(os.path.join(out, "icon-maskable-512.png"))
print("Icons generated:", os.listdir(out))
