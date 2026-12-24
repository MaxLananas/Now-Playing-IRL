#!/usr/bin/env python3
"""Render README previews that faithfully port the mod's HUD drawing code.

Layout/colors are copied from the Java sources:
  - client/hud/Theme.java        (theme palette)
  - client/hud/NowPlayingHud.java (widget 210x62, padding 8, album 48px at (8,9),
    title/artist/source lines, progress bar, pulse dot, pause bars)
  - client/hud/HudAnimator.java   (rotation)
Rendered at 3x with Pillow over AI-generated voxel landscapes (bg-*.jpg) and
AI-generated square cover art (cover-*.jpg). These are illustrative renders,
not screenshots taken from a running game.
"""
from PIL import Image, ImageDraw, ImageFont

BASE = "assets/readme"
FONT = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
SCALE = 3
W, H, PAD, ALBUM = 210, 62, 8, 48
OPACITY = 0.9  # ModConfig default

# Theme.java: primary, secondary, text, accent, background (ARGB)
THEMES = {
    "cherry":   (0xFFB7C5, 0xFFC0CB, 0xFFFFFF, 0x8B4557, (26, 10, 20, 0xCC)),
    "purple":   (0x9B59B6, 0xBB8FCE, 0xFFFFFF, 0x6C3483, (26, 10, 32, 0xCC)),
    "ocean":    (0x3498DB, 0x85C1E9, 0xFFFFFF, 0x21618C, (10, 20, 26, 0xCC)),
    "sunset":   (0xE74C3C, 0xF1948A, 0xFFFFFF, 0xC0392B, (26, 20, 10, 0xCC)),
    "midnight": (0x5D6DFF, 0x9AA5FF, 0xFFFFFF, 0x2B3491, (5, 6, 15, 0xCC)),
    "neon":     (0x00FFD1, 0x7C4DFF, 0xFFFFFF, 0x00BFA5, (3, 10, 10, 0xCC)),
    "lava":     (0xFF5722, 0xFFAB91, 0xFFFFFF, 0xBF360C, (23, 8, 5, 0xCC)),
    "mono":     (0xEAEAEA, 0xBDBDBD, 0xFFFFFF, 0x616161, (10, 10, 10, 0xCC)),
}


def rgb(c):
    return ((c >> 16) & 255, (c >> 8) & 255, c & 255)


def a255(alpha_byte, factor):
    return int(alpha_byte * factor)


def R(v):
    return int(round(v * SCALE))


def trim(draw_font, text, max_px):
    if draw_font.getlength(text) <= max_px:
        return text
    while text and draw_font.getlength(text) > max_px:
        text = text[:-1]
    return text


def album_tile(theme, cover_path):
    """48x48 gui tile: cover photo, or the vinyl fallback drawn by drawVinyl()."""
    size = R(ALBUM)
    if cover_path:
        return Image.open(cover_path).convert("RGB").resize((size, size), Image.LANCZOS).convert("RGBA")
    tile = Image.new("RGBA", (size, size), (26, 26, 26, 255))
    d = ImageDraw.Draw(tile)
    ring = (42, 42, 42, 255)
    i = 4
    while i < ALBUM / 2 - 6:
        d.rectangle([R(i), R(i), R(ALBUM - i), R(i + 1)], fill=ring)
        d.rectangle([R(i), R(ALBUM - i - 1), R(ALBUM - i), R(ALBUM - i)], fill=ring)
        i += 4
    ls = ALBUM // 3
    d.rectangle([R(ALBUM // 2 - ls // 2), R(ALBUM // 2 - ls // 2),
                 R(ALBUM // 2 + ls // 2), R(ALBUM // 2 + ls // 2)],
                fill=rgb(theme[0]) + (255,))
    d.rectangle([R(ALBUM // 2 - 2), R(ALBUM // 2 - 2), R(ALBUM // 2 + 2), R(ALBUM // 2 + 2)], fill=(0, 0, 0, 255))
    return tile


def render_widget(theme_name, title, artist, source=None, cover_path=None,
                  playing=True, progress=None, rotation=0.0, compact=False):
    th = THEMES[theme_name]
    primary, secondary, text_c, accent, bg = th
    h = 42 if compact else H
    img = Image.new("RGBA", (R(W), R(h)), (0, 0, 0, 0))
    d = ImageDraw.Draw(img, "RGBA")
    ta = a255(255, OPACITY)
    # drawBackground(): square with 2px-cut corners, primary border, accent top line
    bgc = bg[:3] + (a255(bg[3], OPACITY),)
    d.rectangle([R(2), 0, R(W - 2), R(h)], fill=bgc)
    d.rectangle([0, R(2), R(W), R(h - 2)], fill=bgc)
    d.rectangle([R(1), R(1), R(W - 1), R(h - 1)], fill=bgc)
    bc = rgb(primary) + (a255(255, OPACITY * 0.85),)
    d.rectangle([R(2), 0, R(W - 2), R(1)], fill=bc)
    d.rectangle([R(2), R(h - 1), R(W - 2), R(h)], fill=bc)
    d.rectangle([0, R(2), R(1), R(h - 2)], fill=bc)
    d.rectangle([R(W - 1), R(2), R(W), R(h - 2)], fill=bc)
    d.rectangle([R(2), R(1), R(W - 2), R(2)], fill=rgb(accent) + (a255(255, OPACITY * 0.35),))
    # album art (rotated square texture, vinyl fallback when no texture)
    size = min(ALBUM, h - 10)
    tile = album_tile(th, cover_path)
    if size != ALBUM:
        tile = tile.resize((R(size), R(size)), Image.LANCZOS)
    if rotation:
        tile = tile.rotate(-rotation, resample=Image.BICUBIC, expand=True)
    cx, cy = PAD + ALBUM // 2, PAD + 1 + size // 2
    img.paste(tile, (R(cx) - tile.size[0] // 2, R(cy) - tile.size[1] // 2), tile)
    d = ImageDraw.Draw(img, "RGBA")
    # text lines: title (text), artist (secondary), source • album (accent)
    tx = PAD + ALBUM + PAD
    max_px = R(W - tx - PAD)
    f = ImageFont.truetype(FONT, R(8))
    d.text((R(tx), R(PAD + 2)), trim(f, title, max_px), font=f, fill=rgb(text_c) + (ta,))
    d.text((R(tx), R(PAD + 15)), trim(f, artist, max_px), font=f, fill=rgb(secondary) + (ta,))
    if source and not compact:
        d.text((R(tx), R(PAD + 28)), trim(f, source, max_px), font=f, fill=rgb(accent) + (ta,))
    # progress bar (full width) or pulse dot, exactly like drawPlaying()
    if progress is not None and not compact:
        bw, bx, by = W - 2 * PAD, PAD, h - 7
        d.rectangle([R(bx), R(by), R(bx + bw), R(by + 3)], fill=(51, 51, 51, ta))
        d.rectangle([R(bx), R(by), R(bx + int(bw * progress)), R(by + 3)], fill=rgb(primary) + (ta,))
    elif not compact:
        dot = 4
        dx, dy = W - PAD - 5, h - PAD - 4
        col = rgb(primary) if playing else (136, 136, 136)
        d.rectangle([R(dx - dot // 2), R(dy - dot // 2), R(dx + dot // 2), R(dy + dot // 2)], fill=col + (ta,))
    # paused indicator: two bars drawn as rects (not the missing U+275A glyph)
    if not playing:
        px = W - PAD - 13
        pc = rgb(text_c) + (ta,)
        d.rectangle([R(px), R(PAD + 3), R(px + 2), R(PAD + 11)], fill=pc)
        d.rectangle([R(px + 4), R(PAD + 3), R(px + 6), R(PAD + 11)], fill=pc)
    return img


def compose(bg_path, out_path, widgets):
    bg = Image.open(bg_path).convert("RGB")
    if bg.size != (1920, 1080):
        bg = bg.resize((1920, 1080), Image.LANCZOS)
    canvas = bg.convert("RGBA")
    for (x, y, kw) in widgets:  # x, y in gui px (canvas is 640x360 gui px)
        wimg = render_widget(**kw)
        canvas.alpha_composite(wimg, (R(x), R(y)))
    canvas.convert("RGB").save(out_path, quality=88)
    print("wrote", out_path)


def rotation_gif():
    bg = Image.open(f"{BASE}/bg-sunset.jpg").convert("RGB").resize((1920, 1080), Image.LANCZOS)
    crop = bg.crop((0, 620, 960, 1080)).resize((960, 460), Image.LANCZOS).convert("RGBA")  # gui (0,207)-(320,360)
    frames = []
    for ang in range(0, 360, 15):
        frame = crop.copy()
        wimg = render_widget("sunset", "Spinning Vinyl Nights", "DJ Aurora",
                               source="Spotify", cover_path=f"{BASE}/cover-electronic.jpg",
                               playing=True, progress=0.42, rotation=ang)
        frame.alpha_composite(wimg, (R(18), R(278)))  # bottom-left, 10px margin like BOTTOM_LEFT
        frames.append(frame.convert("RGB"))
    frames[0].save(f"{BASE}/preview-rotation.gif", save_all=True, append_images=frames[1:],
                   duration=90, loop=0, optimize=True)
    print("wrote", f"{BASE}/preview-rotation.gif")


if __name__ == "__main__":
    # Mirrors the reported screenshot (default Cherry Blossom theme), with the
    # pause bars now drawn as rects instead of the "?" glyph.
    compose(f"{BASE}/bg-sunset.jpg", f"{BASE}/preview-paused.jpg", [
        (10, 288, dict(theme_name="cherry", title="Crawling", artist="Linkin Park",
                       source="Spotify", cover_path=f"{BASE}/cover-rock.jpg", playing=False)),
    ])
    compose(f"{BASE}/bg-mountains.jpg", f"{BASE}/preview-playing.jpg", [
        (10, 288, dict(theme_name="sunset", title="Midnight Drive", artist="Neon Coastline",
                       source="Spotify • Neon Horizons", cover_path=f"{BASE}/cover-electronic.jpg",
                       playing=True, progress=0.42)),
        (230, 288, dict(theme_name="midnight", title="Starlight Avenue", artist="The Echoes",
                        source="Apple Music", cover_path=None, playing=True)),
        (420, 10, dict(theme_name="neon", title="Cyber Rain", artist="Vector Seven",
                       cover_path=None, playing=True, compact=True)),
    ])
    compose(f"{BASE}/bg-sunset.jpg", f"{BASE}/preview-rotated.jpg", [
        (10, 288, dict(theme_name="cherry", title="Spinning Vinyl Nights", artist="DJ Aurora",
                       source="Spotify", cover_path=f"{BASE}/cover-rock.jpg", playing=True, rotation=37)),
    ])
    rotation_gif()
    print("done")
