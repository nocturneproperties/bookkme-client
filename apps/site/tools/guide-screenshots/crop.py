import os
from pathlib import Path
from PIL import ImageDraw, Image
ROOT = str(Path(__file__).resolve().parents[4] / "apps/site/src/jsMain/resources/public/screenshots")
RING = (10, 132, 255, 255)

def save(image, audience, lang, theme, name, crop, rings, radius=None):
    x, y, w, h = crop
    s = 3
    part = image.crop((round(x * s), round(y * s), round((x + w) * s), round((y + h) * s)))
    d = ImageDraw.Draw(part)
    for ring in rings:
        rx, ry, rw, rh = ring[:4]
        rr = ring[4] if len(ring) > 4 else radius
        g = 3
        box = [(rx - x - g) * s, (ry - y - g) * s, (rx - x + rw + g) * s, (ry - y + rh + g) * s]
        r = (rr if rr is not None else min(rw, rh) / 2 + g) * s
        d.rounded_rectangle(box, radius=r, outline=RING, width=round(2.5 * s))
    out_dir = f"{ROOT}/{audience}/{lang}/{theme}"
    os.makedirs(out_dir, exist_ok=True)
    out = f"{out_dir}/{name}.webp"
    part.resize((round(w * 2), round(h * 2)), Image.LANCZOS).convert("RGB").save(out, "WEBP", quality=88, method=6)
    return out
