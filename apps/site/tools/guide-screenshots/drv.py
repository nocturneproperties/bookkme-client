import json, os, socket, subprocess, sys, time
from glob import glob
from pathlib import Path
import xml.etree.ElementTree as ET
from PIL import Image
from crop import save

REPO = Path(__file__).resolve().parents[4]
BUILD = REPO / "apps/site/build/guide-screenshots"
BUNDLE = "me.bookk.ios.dev"
LOCALES = {"en": "en_GB", "uk": "uk_UA", "pl": "pl_PL"}
ELEMENT_TYPES = {
    7: "Alert", 9: "Button", 43: "Image", 45: "SearchField", 48: "StaticText", 49: "TextField", 40: "Switch",
    50: "SecureTextField", 52: "TextView", 39: "PickerWheel", 36: "ActivityIndicator", 5: "Sheet",
}
ELEMENT_CLASSES = {
    "_UIAlertControllerPhoneTVMacView": "Alert", "_UICalendarDateViewCell": "DateCell", "_UICalendarHeaderView": "CalendarMonth",
    "_UIDatePickerCompactTimeLabel": "TimeField", "_UIGrabber": "Grabber", "SwiftUI.VerticalTextView": "TextField",
}
QUIET_MS, TIMEOUT_MS = 90, 15000

DEVICE = None
_connection = None
_tree = None


def use_simulator(udid):
    global DEVICE
    DEVICE = udid


def agent_library():
    source, library = Path(__file__).with_name("capture_agent.m"), BUILD / "capture_agent.dylib"
    if not library.exists() or library.stat().st_mtime < source.stat().st_mtime:
        BUILD.mkdir(parents=True, exist_ok=True)
        frameworks = [part for name in ("UIKit", "Contacts", "CoreGraphics", "IOSurface", "QuartzCore") for part in ("-framework", name)]
        subprocess.run(["xcrun", "--sdk", "iphonesimulator", "clang", "-arch", "arm64", "-mios-simulator-version-min=17.0", "-dynamiclib", "-fobjc-arc", *frameworks, "-o", str(library), str(source)], check=True)
    return str(library)


def simctl(*arguments, **options):
    return subprocess.run(["xcrun", "simctl", *arguments], check=True, capture_output=True, text=True, **options).stdout


def launch(language, email=None):
    global _connection, _tree
    subprocess.run(["xcrun", "simctl", "terminate", DEVICE, BUNDLE], capture_output=True)
    port = free_port()
    environment = dict(os.environ, SIMCTL_CHILD_DYLD_INSERT_LIBRARIES=agent_library(), SIMCTL_CHILD_BOOKKME_CAPTURE_PORT=str(port))
    if email:
        environment["SIMCTL_CHILD_BOOKKME_CAPTURE_EMAIL"] = email
    simctl("launch", DEVICE, BUNDLE, "-AppleLanguages", f"({language})", "-AppleLocale", LOCALES[language], env=environment)
    _connection = connect(port)
    _tree = None


def free_port():
    with socket.socket() as probe:
        probe.bind(("127.0.0.1", 0))
        return probe.getsockname()[1]


def connect(port, seconds=20):
    deadline = time.time() + seconds
    while time.time() < deadline:
        try:
            return socket.create_connection(("127.0.0.1", port), timeout=30).makefile("rw")
        except ConnectionRefusedError:
            time.sleep(0.05)
    raise RuntimeError("the capture library did not start inside the app")


def tell(command, **arguments):
    _connection.write(json.dumps({"do": command, **arguments}) + "\n")
    _connection.flush()
    line = _connection.readline()
    if not line:
        raise RuntimeError(f"the app stopped at {command!r}")
    reply = json.loads(line)
    if isinstance(reply, dict) and "error" in reply:
        raise RuntimeError(f"{command}: {reply['error']}")
    return reply


def settle(quiet=QUIET_MS):
    tell("settle", quiet=quiet, timeout=TIMEOUT_MS)


def touched():
    global _tree
    _tree = None
    settle()


def dump(fresh=False):
    global _tree
    if fresh or _tree is None:
        _tree = [element(item) for item in tell("tree")]
    return _tree


def wait_for(pick, what, seconds=30):
    deadline = time.time() + seconds
    while time.time() < deadline:
        found = pick(dump(fresh=True))
        if found:
            settle()
            return pick(dump(fresh=True)) or found
        time.sleep(0.1)
    raise LookupError(f"{what} did not appear in {seconds} s")


def element(item):
    x, y, width, height = item["rect"]
    return {
        "type": ELEMENT_CLASSES.get(item["class"]) or ELEMENT_TYPES.get(item["type"], str(item["type"])), "label": item.get("label"), "value": item.get("value"),
        "enabled": item["enabled"], "rect": {"x": x, "y": y, "width": width, "height": height},
    }


def text_of(e):
    return e["label"] or e["value"] or ""


def visible(e):
    return 0 <= e["rect"]["x"] < 402 and e["rect"]["y"] < 874


def find(text, typ=None, els=None, prefix=False, index=0, ymin=0):
    source = els if els is not None else dump()
    hits = [e for e in source if visible(e) and (typ is None or e["type"] == typ) and e["rect"]["y"] >= ymin and
            (text_of(e).startswith(text) if prefix else text_of(e) == text)]
    if len(hits) <= index:
        raise LookupError(f"not found: {text!r} {typ}")
    return hits[index]


def first(els, pred):
    hits = [e for e in els if pred(e) and 0 <= e["rect"]["x"] < 402]
    return sorted(hits, key=lambda e: e["rect"]["y"])[0] if hits else None


def center(e):
    r = e["rect"]
    return r["x"] + r["width"] / 2, r["y"] + r["height"] / 2


def tap(target):
    x, y = center(target) if isinstance(target, dict) else target
    tell("tap", x=x, y=y)
    touched()


def drag(x1, y1, x2, y2, ms=200):
    tell("drag", x=x1, y=y1, toX=x2, toY=y2, ms=ms)
    touched()


def scroll(distance):
    moved = tell("scroll", x=201, y=400, by=distance)["moved"]
    touched()
    return abs(moved) >= 1


def set_time(hour, minute):
    tell("time", hour=hour, minute=minute)
    touched()


def scroll_to_top():
    tell("top")
    touched()


def reveal(pick, lo=150, hi=620, tries=12, direction=1):
    for _ in range(tries):
        els = dump()
        e = pick(els)
        if e is not None and lo <= e["rect"]["y"] <= hi:
            return e, els
        moved = scroll(300 * direction if e is None else e["rect"]["y"] - (lo + hi) / 2)
        if not moved and e is not None and 110 <= e["rect"]["y"] <= 740:
            return e, els
        if not moved:
            break
    raise LookupError("could not reveal element")


def show_theme(theme, quiet=QUIET_MS):
    tell("theme", style=theme)
    settle(quiet)


def raw():
    path = BUILD / f"{DEVICE}.bgra"
    size = tell("screen", path=str(path))
    return Image.frombuffer("RGB", (size["width"], size["height"]), path.read_bytes(), "raw", "BGRX", size["row"], 1)


_strings = {}


def strings(language):
    if language not in _strings:
        folder = "base" if language == "en" else language
        found = {}
        for pattern in ("feature/*/presentation", "designsystem", "core/*", "library/*/*"):
            for file in glob(f"{REPO}/{pattern}/src/commonMain/moko-resources/{folder}/strings.xml"):
                for entry in ET.parse(file).getroot():
                    if entry.get("name"):
                        found[entry.get("name")] = (entry.text or "").replace("\\'", "'").replace("\\n", "\n")
        _strings[language] = found
    return _strings[language]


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
