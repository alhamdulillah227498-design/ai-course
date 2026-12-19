#!/usr/bin/env python3
"""CI me icon-1024.png.b64 se Android/iOS icon + splash PNGs banao."""
import base64, os, pathlib
from PIL import Image

root = pathlib.Path(__file__).parent
icon = Image.open(root / "icon-1024.png").convert("RGB") if (root / "icon-1024.png").exists() else None
if icon is None:
    data = base64.b64decode((root / "icon-1024.png.b64").read_text())
    (root / "icon-1024.png").write_bytes(data)
    icon = Image.open(root / "icon-1024.png").convert("RGB")

sizes = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
for d, s in sizes.items():
    folder = root / f"android/app/src/main/res/mipmap-{d}"
    folder.mkdir(parents=True, exist_ok=True)
    for name in ["ic_launcher.png", "ic_launcher_round.png", "ic_launcher_foreground.png"]:
        icon.resize((s, s), Image.LANCZOS).save(folder / name)

# Android splash (dark background, beech me icon)
for d, (w, h) in {"drawable": (1080, 1920), "drawable-land-mdpi": (800, 480),
                  "drawable-land-hdpi": (1280, 720), "drawable-land-xhdpi": (1600, 960),
                  "drawable-land-xxhdpi": (1920, 1280), "drawable-land-xxxhdpi": (2560, 1440),
                  "drawable-port-mdpi": (480, 800), "drawable-port-hdpi": (720, 1280),
                  "drawable-port-xhdpi": (960, 1600), "drawable-port-xxhdpi": (1280, 1920),
                  "drawable-port-xxxhdpi": (1440, 2560)}.items():
    folder = root / f"android/app/src/main/res/{d}"
    folder.mkdir(parents=True, exist_ok=True)
    img = Image.new("RGB", (w, h), (15, 15, 18))
    s = min(w, h) // 3
    img.paste(icon.resize((s, s), Image.LANCZOS), ((w - s) // 2, (h - s) // 2))
    img.save(folder / "splash.png")

# iOS icon + splash
appicon = root / "ios/App/App/Assets.xcassets/AppIcon.appiconset"
appicon.mkdir(parents=True, exist_ok=True)
icon.save(appicon / "AppIcon-512@2x.png")
splash_dir = root / "ios/App/App/Assets.xcassets/Splash.imageset"
splash_dir.mkdir(parents=True, exist_ok=True)
img = Image.new("RGB", (2732, 2732), (15, 15, 18))
img.paste(icon.resize((800, 800), Image.LANCZOS), ((2732 - 800) // 2, (2732 - 800) // 2))
for name in ["splash-2732x2732.png", "splash-2732x2732-1.png", "splash-2732x2732-2.png"]:
    img.save(splash_dir / name)
print("icons + splash ready")
