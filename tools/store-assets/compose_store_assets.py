#!/usr/bin/env python3
"""Compose Play Store listing images from raw JVM screenshots.

Reads:
  store-assets/raw/{lang}/{theme}/{screen}.png
  tools/store-assets/headlines.json
  app artwork under app/src/main/res

Writes:
  store-assets/play/{lang}/phone/{nn}-{screen}.png   1080x1920
  store-assets/play/{lang}/feature-graphic.png        1024x500
"""

from __future__ import annotations

import json
import sys
from pathlib import Path

from PIL import Image, ImageDraw, ImageFilter, ImageFont

ROOT = Path(__file__).resolve().parents[2]
RAW = ROOT / "store-assets" / "raw"
OUT = ROOT / "store-assets" / "play"
HEADLINES = Path(__file__).with_name("headlines.json")
RES = ROOT / "app" / "src" / "main" / "res"

# Fishbowl theme tokens from Color.kt / themes.xml.
CREAM = (250, 246, 238, 255)
CREAM_DEEP = (244, 237, 224, 255)
INK = (28, 25, 23, 255)
INK_SOFT = (87, 79, 70, 255)
PRIMARY = (38, 98, 182, 255)
SKY = (143, 202, 255, 255)
BLUE = (71, 121, 215, 255)
WHITE = (255, 255, 255, 255)

PHONE = (1080, 1920)
FEATURE = (1024, 500)

FONT_REG = "/usr/share/fonts/truetype/noto/NotoSans-Regular.ttf"
FONT_BOLD = "/usr/share/fonts/truetype/noto/NotoSans-Bold.ttf"


def font(path: str, size: int) -> ImageFont.FreeTypeFont:
    return ImageFont.truetype(path, size)


def rounded_mask(size: tuple[int, int], radius: int) -> Image.Image:
    mask = Image.new("L", size, 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, size[0] - 1, size[1] - 1), radius, fill=255)
    return mask


def drop_shadow(size: tuple[int, int], radius: int, blur: int, opacity: int) -> Image.Image:
    shadow = Image.new("RGBA", (size[0] + blur * 4, size[1] + blur * 4), (0, 0, 0, 0))
    draw = ImageDraw.Draw(shadow)
    inset = blur * 2
    draw.rounded_rectangle(
        (inset, inset, inset + size[0] - 1, inset + size[1] - 1),
        radius,
        fill=(28, 25, 23, opacity),
    )
    return shadow.filter(ImageFilter.GaussianBlur(blur))


def wrap_text(draw: ImageDraw.ImageDraw, text: str, typeface: ImageFont.FreeTypeFont, max_width: int) -> list[str]:
    words = text.split()
    lines: list[str] = []
    current = ""
    for word in words:
        trial = word if not current else f"{current} {word}"
        if draw.textlength(trial, font=typeface) <= max_width:
            current = trial
        else:
            if current:
                lines.append(current)
            current = word
    if current:
        lines.append(current)
    return lines or [text]


def fit_headline(draw: ImageDraw.ImageDraw, text: str, max_width: int, max_lines: int = 2) -> tuple[ImageFont.FreeTypeFont, list[str]]:
    for size in range(64, 39, -2):
        typeface = font(FONT_BOLD, size)
        lines = wrap_text(draw, text, typeface, max_width)
        if len(lines) <= max_lines:
            return typeface, lines
    typeface = font(FONT_BOLD, 40)
    return typeface, wrap_text(draw, text, typeface, max_width)


def paste_rounded(canvas: Image.Image, image: Image.Image, xy: tuple[int, int], radius: int) -> None:
    mask = rounded_mask(image.size, radius)
    canvas.paste(image, xy, mask)


def compose_phone(raw: Image.Image, headline: str) -> Image.Image:
    canvas = Image.new("RGBA", PHONE, CREAM)
    draw = ImageDraw.Draw(canvas)

    # Soft brand wash behind the headline, matching the launcher gradient.
    wash = Image.new("RGBA", PHONE, (0, 0, 0, 0))
    wash_draw = ImageDraw.Draw(wash)
    wash_draw.ellipse((-180, -260, 720, 420), fill=SKY[:3] + (70,))
    wash_draw.ellipse((520, -200, 1280, 380), fill=BLUE[:3] + (36,))
    canvas = Image.alpha_composite(canvas, wash)
    draw = ImageDraw.Draw(canvas)

    eyebrow = font(FONT_REG, 28)
    draw.text((72, 64), "Fishbowl", font=eyebrow, fill=PRIMARY)

    typeface, lines = fit_headline(draw, headline, PHONE[0] - 144)
    y = 112
    for line in lines:
        draw.text((72, y), line, font=typeface, fill=INK)
        y += int(typeface.size * 1.18)

    top = max(y + 36, 280)
    side = 56
    bottom = 48
    avail_w = PHONE[0] - side * 2
    avail_h = PHONE[1] - top - bottom
    scale = min(avail_w / raw.width, avail_h / raw.height)
    shot_w = int(raw.width * scale)
    shot_h = int(raw.height * scale)
    shot = raw.convert("RGBA").resize((shot_w, shot_h), Image.Resampling.LANCZOS)

    radius = 48
    x = (PHONE[0] - shot_w) // 2
    shadow = drop_shadow((shot_w, shot_h), radius, blur=22, opacity=48)
    canvas.alpha_composite(shadow, (x - 44, top - 28))
    paste_rounded(canvas, shot, (x, top), radius)
    return canvas.convert("RGB")


def load_bowl() -> Image.Image:
    bowl = Image.open(RES / "drawable-nodpi" / "fishbowl_dry.webp").convert("RGBA")
    water = Image.open(RES / "drawable-nodpi" / "fishbowl_water.webp").convert("RGBA")
    fish = Image.open(RES / "drawable-nodpi" / "fish_goldfish.webp").convert("RGBA")
    composed = bowl.copy()
    water = water.resize(bowl.size, Image.Resampling.LANCZOS)
    # Water art is authored to sit inside the bowl; overlay then the fish.
    composed.alpha_composite(water)
    fish_side = int(bowl.width * 0.28)
    fish = fish.resize((fish_side, fish_side), Image.Resampling.LANCZOS)
    fx = (bowl.width - fish_side) // 2
    fy = int(bowl.height * 0.42)
    composed.alpha_composite(fish, (fx, fy))
    return composed


def compose_feature(title: str, subtitle: str) -> Image.Image:
    canvas = Image.new("RGBA", FEATURE, CREAM)
    wash = Image.new("RGBA", FEATURE, (0, 0, 0, 0))
    wash_draw = ImageDraw.Draw(wash)
    wash_draw.ellipse((-80, -160, 420, 340), fill=SKY[:3] + (90,))
    wash_draw.ellipse((620, 80, 1180, 620), fill=BLUE[:3] + (40,))
    canvas = Image.alpha_composite(canvas, wash)

    bowl = load_bowl()
    bowl_side = 360
    bowl = bowl.resize((bowl_side, bowl_side), Image.Resampling.LANCZOS)
    canvas.alpha_composite(bowl, (FEATURE[0] - bowl_side - 48, (FEATURE[1] - bowl_side) // 2 + 8))

    draw = ImageDraw.Draw(canvas)
    title_font = font(FONT_BOLD, 72)
    sub_font = font(FONT_REG, 30)
    draw.text((64, 168), title, font=title_font, fill=INK)
    # Wrap the subtitle so Greek still fits beside the bowl.
    lines = wrap_text(draw, subtitle, sub_font, 560)
    y = 262
    for line in lines:
        draw.text((64, y), line, font=sub_font, fill=INK_SOFT)
        y += 40
    return canvas.convert("RGB")


def main() -> int:
    spec = json.loads(HEADLINES.read_text())
    screens: list[str] = spec["screens"]
    theme: str = spec.get("storeTheme", "light")
    missing: list[str] = []

    for lang, copy in spec["languages"].items():
        phone_dir = OUT / lang / "phone"
        phone_dir.mkdir(parents=True, exist_ok=True)
        for index, screen in enumerate(screens, start=1):
            raw_path = RAW / lang / theme / f"{screen}.png"
            if not raw_path.is_file():
                missing.append(str(raw_path.relative_to(ROOT)))
                continue
            framed = compose_phone(Image.open(raw_path), copy["screens"][screen])
            framed.save(phone_dir / f"{index:02d}-{screen}.png", "PNG")

        feature = compose_feature(copy["featureTitle"], copy["featureSubtitle"])
        (OUT / lang).mkdir(parents=True, exist_ok=True)
        feature.save(OUT / lang / "feature-graphic.png", "PNG")

        # Dark raws stay available for a later listing; frame them too when present.
        dark_dir = OUT / lang / "phone-dark"
        for index, screen in enumerate(screens, start=1):
            raw_path = RAW / lang / "dark" / f"{screen}.png"
            if not raw_path.is_file():
                continue
            dark_dir.mkdir(parents=True, exist_ok=True)
            framed = compose_phone(Image.open(raw_path), copy["screens"][screen])
            framed.save(dark_dir / f"{index:02d}-{screen}.png", "PNG")

    if missing:
        print("Missing raw screenshots:", file=sys.stderr)
        for path in missing:
            print(f"  {path}", file=sys.stderr)
        return 1
    print(f"Wrote Play assets under {OUT.relative_to(ROOT)}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
