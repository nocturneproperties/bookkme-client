import glob, json, os, shutil, subprocess, sys, time
from pathlib import Path
from crop import save
from PIL import Image
REPO = Path(__file__).resolve().parents[4]

def _booted():
    devices = json.loads(subprocess.run(["xcrun", "simctl", "list", "devices", "booted", "-j"], capture_output=True, text=True, check=True).stdout)["devices"]
    booted = [d["udid"] for ds in devices.values() for d in ds if d["state"] == "Booted"]
    if len(booted) != 1: raise SystemExit(f"Boot one iPhone 17 simulator, or pick one with SIMULATOR=<udid>. Booted: {booted}")
    return booted[0]

DEV = os.environ.get("SIMULATOR") or _booted()
M = os.environ.get("MOBILECLI") or shutil.which("mobilecli") or sys.exit("Install mobilecli (npm i -g mobilecli) or set MOBILECLI")
BUNDLE = "me.bookk.ios.dev"
RAW = str(REPO / "apps/site/build/guide-screenshots/raw")
os.makedirs(RAW, exist_ok=True)

def run(*a):
    r = subprocess.run([M, *a, "--device", DEV], capture_output=True, text=True)
    if r.returncode: raise RuntimeError(r.stdout + r.stderr)
    return r.stdout

def flat(els, out):
    for e in els:
        out.append(e)
        flat(e.get("children", []), out)
    return out

_tree = None

def dump(fresh=False):
    global _tree
    if fresh or _tree is None:
        _tree = flat(json.loads(run("dump", "ui", "--full"))["data"]["elements"], [])
    return _tree

def touched(wait):
    global _tree
    _tree = None
    time.sleep(wait)

def text_of(e):
    return e.get("label") or e.get("name") or e.get("value") or ""

def visible(e):
    return 0 <= e["rect"]["x"] < 402 and e["rect"]["y"] < 874

def find(text, typ=None, els=None, prefix=False, index=0, ymin=0, tries=3):
    for attempt in range(1 if els is not None else tries):
        source = els if els is not None else dump(fresh=attempt > 0)
        hits = [e for e in source if visible(e) and (typ is None or e["type"] == typ) and e["rect"]["y"] >= ymin and
                (text_of(e).startswith(text) if prefix else text_of(e) == text)]
        if len(hits) > index:
            return hits[index]
    raise LookupError(f"not found: {text!r} {typ}")

def center(e):
    r = e["rect"]; return r["x"] + r["width"] / 2, r["y"] + r["height"] / 2

def tap(target, wait=0.5):
    x, y = center(target) if isinstance(target, dict) else target
    run("io", "tap", f"{round(x)},{round(y)}")
    touched(wait)

def hooks():
    source = Path(__file__).with_name("capture_hooks.m")
    library = REPO / "apps/site/build/guide-screenshots/capture_hooks.dylib"
    if not library.exists() or library.stat().st_mtime < source.stat().st_mtime:
        subprocess.run(["xcrun", "--sdk", "iphonesimulator", "clang", "-arch", "arm64", "-mios-simulator-version-min=17.0", "-dynamiclib", "-fobjc-arc", "-framework", "UIKit", "-framework", "QuartzCore", "-o", str(library), str(source)], check=True)
    return str(library)

def launch(lang):
    subprocess.run(["xcrun", "simctl", "terminate", DEV, BUNDLE], capture_output=True)
    loc = {"en": "en_GB", "uk": "uk_UA", "pl": "pl_PL"}[lang]
    env = dict(os.environ, SIMCTL_CHILD_DYLD_INSERT_LIBRARIES=hooks())
    subprocess.run(["xcrun", "simctl", "launch", DEV, BUNDLE, "-AppleLanguages", f"({lang})", "-AppleLocale", loc], check=True, capture_output=True, env=env)
    touched(1.5)

def show_theme(theme):
    subprocess.run(["xcrun", "simctl", "spawn", DEV, "notifyutil", "-p", f"bookkme.capture.{theme}"], check=True)
    time.sleep(0.3)

def raw(name):
    p = f"{RAW}/{name}.png"
    subprocess.run(["xcrun", "simctl", "io", DEV, "screenshot", p], check=True, capture_output=True)
    return Image.open(p).convert("RGBA")

import xml.etree.ElementTree as _ET
_APP = str(REPO)
_cache = {}
def strings(lang):
    if lang not in _cache:
        d = {}
        folder = "base" if lang == "en" else lang
        for f in glob.glob(f"{_APP}/feature/*/presentation/src/commonMain/moko-resources/{folder}/strings.xml") + glob.glob(f"{_APP}/designsystem/src/commonMain/moko-resources/{folder}/strings.xml") + glob.glob(f"{_APP}/core/*/src/commonMain/moko-resources/{folder}/strings.xml") + glob.glob(f"{_APP}/library/*/*/src/commonMain/moko-resources/{folder}/strings.xml"):
            for e in _ET.parse(f).getroot():
                if e.get("name"):
                    d[e.get("name")] = (e.text or "").replace("\\'", "'").replace("\\n", "\n")
        _cache[lang] = d
    return _cache[lang]

def bg(img, y):
    return img.getpixel((4 * 3, round(y * 3)))[:3]

def same(a, b, tol=6):
    return all(abs(p - q) <= tol for p, q in zip(a, b))

def card(img, y, x=201, run=9):
    b = bg(img, y)
    s = 3
    px = x * s
    def edge(start, step):
        pos, streak = start, 0
        while 0 < pos < img.height - 1:
            nxt = pos + step
            if same(img.getpixel((px, nxt))[:3], b, 3):
                streak += 1
                if streak >= run:
                    return nxt - step * (run - 1) - step
            else:
                streak = 0
            pos = nxt
        return pos
    top = edge(round(y * s), -1)
    bot = edge(round(y * s), 1)
    return [16, top / s, 370, (bot - top + 1) / s]

def drag(x1, y1, x2, y2, ms=900, wait=0.5):
    run("io", "drag", f"{round(x1)},{round(y1)},{round(x2)},{round(y2)}", "--duration", str(ms))
    touched(wait)

def reveal(pick, lo=150, hi=620, tries=12, direction=1):
    last = None
    for _ in range(tries):
        els = dump()
        e = pick(els)
        if e is not None and lo <= e["rect"]["y"] <= hi:
            return e, els
        if e is not None and last == e["rect"]["y"] and 110 <= last <= 740:
            return e, els
        last = e["rect"]["y"] if e is not None else None
        if e is None:
            if direction > 0:
                drag(201, 650, 201, 300)
            else:
                drag(201, 250, 201, 600)
            continue
        dy = max(-300, min(300, e["rect"]["y"] - (lo + hi) / 2))
        drag(201, 450, 201, 450 - dy)
    raise LookupError("could not reveal element")

def first(els, pred):
    hits = [e for e in els if pred(e) and 0 <= e["rect"]["x"] < 402]
    return sorted(hits, key=lambda e: e["rect"]["y"])[0] if hits else None
