from PIL import Image
import os

SRC = r"C:\spring\angelo\AnunciosLocDAM\app\src\main\res\drawable\logo_app.png"
BASE = r"C:\spring\angelo\AnunciosLocDAM\app\src\main\res"
BG_COLOR = (7, 17, 30, 255)

DENSITIES = {
    "mipmap-mdpi": 48,
    "mipmap-hdpi": 72,
    "mipmap-xhdpi": 96,
    "mipmap-xxhdpi": 144,
    "mipmap-xxxhdpi": 192,
}

ADAPTIVE_DENSITIES = {
    "mipmap-mdpi": 108,
    "mipmap-hdpi": 162,
    "mipmap-xhdpi": 216,
    "mipmap-xxhdpi": 324,
    "mipmap-xxxhdpi": 432,
}

logo = Image.open(SRC).convert("RGBA")


def fit_logo(canvas_size, padding_ratio=0.12):
    bg = Image.new("RGBA", (canvas_size, canvas_size), BG_COLOR)
    inner = int(canvas_size * (1 - 2 * padding_ratio))
    ratio = min(inner / logo.width, inner / logo.height)
    w, h = int(logo.width * ratio), int(logo.height * ratio)
    resized = logo.resize((w, h), Image.Resampling.LANCZOS)
    x = (canvas_size - w) // 2
    y = (canvas_size - h) // 2
    bg.paste(resized, (x, y), resized)
    return bg


def foreground_layer(canvas_size, padding_ratio=0.18):
    fg = Image.new("RGBA", (canvas_size, canvas_size), (0, 0, 0, 0))
    inner = int(canvas_size * (1 - 2 * padding_ratio))
    ratio = min(inner / logo.width, inner / logo.height)
    w, h = int(logo.width * ratio), int(logo.height * ratio)
    resized = logo.resize((w, h), Image.Resampling.LANCZOS)
    x = (canvas_size - w) // 2
    y = (canvas_size - h) // 2
    fg.paste(resized, (x, y), resized)
    return fg


def background_layer(canvas_size):
    return Image.new("RGBA", (canvas_size, canvas_size), BG_COLOR)


for folder, size in DENSITIES.items():
    out_dir = os.path.join(BASE, folder)
    os.makedirs(out_dir, exist_ok=True)
    icon = fit_logo(size, padding_ratio=0.1)
    icon.save(os.path.join(out_dir, "ic_launcher.png"), "PNG")
    icon.save(os.path.join(out_dir, "ic_launcher_round.png"), "PNG")

for folder, size in ADAPTIVE_DENSITIES.items():
    out_dir = os.path.join(BASE, folder)
    os.makedirs(out_dir, exist_ok=True)
    background_layer(size).save(os.path.join(out_dir, "ic_launcher_background.png"), "PNG")
    foreground_layer(size).save(os.path.join(out_dir, "ic_launcher_foreground.png"), "PNG")

print("Icons generated successfully")
