from PIL import Image, ImageDraw, ImageFont
import os
S = 1024
img = Image.new("RGB", (S, S), (0, 0, 0))
d = ImageDraw.Draw(img)
# red ring
d.ellipse([70, 70, S-70, S-70], outline=(230, 0, 0), width=26)
def font(size):
    for p in ["/System/Library/Fonts/Helvetica.ttc",
              "/System/Library/Fonts/Supplemental/Arial Bold.ttf",
              "/Library/Fonts/Arial Bold.ttf"]:
        if os.path.exists(p):
            try: return ImageFont.truetype(p, size)
            except Exception: pass
    return ImageFont.load_default()
f = font(430)
# "Mr" white + "A" red centered
parts = [("Mr", (255,255,255)), ("A", (230,0,0))]
widths = [d.textlength(t, font=f) for t,_ in parts]
x = (S - sum(widths)) / 2
y = 250
for (t, c), w in zip(parts, widths):
    d.text((x, y), t, font=f, fill=c)
    x += w
f2 = font(120)
t = "PROMPTS"
w = d.textlength(t, font=f2)
d.text(((S-w)/2, 700), t, font=f2, fill=(255,255,255))
out = "MrAarifPrompts/Assets.xcassets/AppIcon.appiconset/AppIcon-1024.png"
os.makedirs(os.path.dirname(out), exist_ok=True)
img.save(out)
print("icon ready", out)
