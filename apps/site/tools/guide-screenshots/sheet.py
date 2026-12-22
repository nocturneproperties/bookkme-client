import sys
from PIL import Image
from pathlib import Path
base = str(Path(__file__).resolve().parents[4] / "apps/site/src/jsMain/resources/public/screenshots")
aud, lang, theme, out, *names = sys.argv[1:]
ims = [Image.open(f"{base}/{aud}/{lang}/{theme}/{n}.webp") for n in names]
W = max(i.width for i in ims); H = sum(i.height + 16 for i in ims)
c = Image.new("RGB", (W, H), (255, 0, 255))
y = 0
for i in ims: c.paste(i, (0, y)); y += i.height + 16
c.save(out)
