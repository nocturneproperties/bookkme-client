import json, sys
from PIL import Image
from crop import save
raw = sys.argv[1]
rects = json.load(open(f"{raw}/rects.json"))
def bottom(r): return r[1] + r[3]
def ring(r, radius): return list(r) + [radius + 3]
for key, d in rects.items():
    lang, mode, name = key.split("-", 2)
    img = Image.open(f"{raw}/{key}.png").convert("RGBA")
    f = d["frame"]; x = f[0] + 1; w = f[2] - 2; fb = bottom(d["button"]) + 8
    b = d["button"]
    if name == "booking-continue":
        top = d["card"][1] - 54
        save(img, "clients", lang, mode, name, [x, top, w, fb - top], [ring(b, 14)])
    elif name == "booking-specialist":
        top = d["heading"][1] - 38
        save(img, "clients", lang, mode, name, [x, top, w, fb - top], [ring(d["cards"], 16), ring(b, 14)])
    elif name == "booking-time":
        top = d["picker"][1] - 16
        save(img, "clients", lang, mode, name, [x, top, w, fb - top], [ring(d["slot"], 16), ring(b, 14)])
    elif name == "booking-review":
        top = d["heading"][1] - 38
        save(img, "clients", lang, mode, name, [x, top, w, bottom(d["note"]) + 16 - top], [ring(d["note"], 14)])
        top = b[1] - 96
        save(img, "clients", lang, mode, "booking-send", [x, top, w, fb - top], [ring(b, 14)])
    print(key)
