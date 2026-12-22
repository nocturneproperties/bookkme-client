import re, glob, xml.etree.ElementTree as ET
from pathlib import Path
REPO = Path(__file__).resolve().parents[4]
G = str(REPO / "apps/site/src/jsMain/kotlin/me/bookk/site/guides")
S = str(REPO / "apps/site/src/commonMain/moko-resources/base/strings.xml")
strings = {e.get('name'): (e.text or '') for e in ET.parse(S).getroot()}
def block_end(s, i):
    d = 0
    while True:
        c = s[i]
        if c == '"': i = s.index('"', i + 1)
        elif c == '(': d += 1
        elif c == ')':
            d -= 1
            if d == 0: return i
        i += 1
total = missing = 0
for f in sorted(glob.glob(G + "/*Guides.kt")):
    s = open(f).read()
    pos = 0
    cur = None
    for m in re.finditer(r'slug = (\w+\.\w+)|GuideStep\(', s):
        if m.group(1): cur = m.group(1); continue
        if m.start() < pos: continue
        end = block_end(s, m.end() - 1)
        body = s[m.end():end]
        pos = end
        total += 1
        key = re.search(r'strings\.(\w+)', body)
        if 'Screenshot(' in body or 'Sketch(' in body: continue
        missing += 1
        k = key.group(1) if key else '?'
        print(f"{f.split('/')[-1]:28} {str(cur):40} {k}: {strings.get(k, '?')[:110]}")
print(total, missing)
