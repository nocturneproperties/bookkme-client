import re
from concurrent.futures import ThreadPoolExecutor
from PIL import ImageChops
from drv import *
LANG = "en"
SAVED = []

def setup(lang):
    global LANG
    LANG = lang

def T(key):
    return strings(LANG)[key]

def relaunch():
    launch(LANG)
    for _ in range(6):
        if any(visible(e) and e["type"] == "Button" and e["rect"]["y"] > 780 and text_of(e) == T("dashboard_item_home") for e in dump(fresh=True)):
            return
    raise RuntimeError(f"the dashboard did not open in {LANG!r}: is the app signed in?")

def follow_system_theme():
    relaunch()
    tap(tab_button(2))
    label = find(T("settings_theme_mode_system"), "StaticText")
    tap((center(label)[0], label["rect"]["y"] - 30))

def tab_button(index):
    return sorted([e for e in dump() if e["type"] == "Button" and e["rect"]["y"] > 790 and e["rect"]["height"] < 60], key=lambda e: e["rect"]["x"])[index]

def bar_buttons(els=None):
    els = els if els is not None else dump()
    return sorted([e for e in els if e["type"] == "Button" and 60 <= e["rect"]["y"] <= 72 and e["rect"]["height"] <= 48], key=lambda e: e["rect"]["x"])

def tf(els):
    return sorted([e for e in els if e["type"] == "TextField" and visible(e)], key=lambda e: e["rect"]["y"])

def button(els, key):
    found = first(els, lambda e: e["type"] == "Button" and text_of(e) == T(key))
    if found is None:
        raise LookupError(f"no button {T(key)!r}")
    return found

def reveal_button(key, lo=300, hi=600):
    return reveal(lambda els: first(els, lambda e: e["type"] == "Button" and text_of(e) == T(key)), lo, hi)

def field_below(els, header_key):
    header = first(els, lambda e: e["type"] == "StaticText" and e["rect"]["width"] == 370 and text_of(e) == T(header_key))
    if header is None:
        return None
    return first(tf(els), lambda e: e["rect"]["y"] > header["rect"]["y"])

def switch_below(els, header_key):
    header = first(els, lambda e: e["type"] == "StaticText" and e["rect"]["width"] == 370 and text_of(e) == T(header_key))
    if header is None:
        return None
    return first(els, lambda e: e["type"] == "Switch" and e["rect"]["width"] == 370 and e["rect"]["y"] > header["rect"]["y"])

def band(r, pad=9):
    x, y, w, h = r
    return [0, y - pad, 402, h + 2 * pad]

def union(*rs):
    x0 = min(r[0] for r in rs); y0 = min(r[1] for r in rs)
    x1 = max(r[0] + r[2] for r in rs); y1 = max(r[1] + r[3] for r in rs)
    return [x0, y0, x1 - x0, y1 - y0]

def R(e):
    r = e["rect"]; return [r["x"], r["y"], r["width"], r["height"]]

def pill(r):
    return list(r) + [r[3] / 2 + 3]

def cardring(r):
    return list(r) + [min(26, r[3] / 2) + 3]

def rowring(field):
    f = R(field)
    return [24, f[1] + f[3] / 2 - 22, 354, 44, 14]

def C(img, y):
    t = card(img, y)
    return [16, t[1], 370, t[3]]

def grab():
    show_theme("light")
    img = raw(f"{LANG}-light")
    show_theme("dark")
    img.dark = raw(f"{LANG}-dark")
    return img

def look(tries=5):
    for _ in range(tries):
        with ThreadPoolExecutor(1) as reader:
            reading = reader.submit(dump, True)
            img = grab()
            els = reading.result()
        show_theme("light")
        if unchanged(img, raw(f"{LANG}-after")):
            return els, img
    raise RuntimeError("the screen keeps changing")

def unchanged(a, b):
    area = (0, 54 * 3, a.width, a.height)
    diff = ImageChops.difference(a.convert("L").crop(area), b.convert("L").crop(area)).point(lambda v: 255 if v > 24 else 0)
    return diff.histogram()[255] < 1500

def shot(name, crop, rings, img):
    if sum(bg(img, crop[1] + 2)) < 300 or sum(bg(img.dark, crop[1] + 2)) > 300:
        raise RuntimeError(f"{name}: the app does not follow the capture theme")
    crop = trim_top(img, crop)
    save(img, "business", LANG, "light", name, crop, rings)
    save(img.dark, "business", LANG, "dark", name, crop, rings)
    SAVED.append(name)

def trim_top(img, crop, limit=5):
    x, top, w, h = crop
    if x != 0:
        return crop
    background = bg(img, top)
    def clean(row):
        return all(same(img.getpixel((px, row))[:3], background, 12) for px in range(16 * 3, 386 * 3, 2))
    start = round(top * 3)
    if clean(start):
        return crop
    for row in range(start + 1, start + limit * 3):
        if clean(row):
            shift = (row - start) / 3
            return [x, top + shift, w, h - shift]
    return crop

def bar_shot(name, els, img, index=-1):
    shot(name, [0, 54, 402, 62], [pill(R(bar_buttons(els)[index]))], img)

def back():
    tap((38, 84))

def sheet_confirm(els=None):
    els = els if els is not None else dump()
    return [e for e in els if e["type"] == "Button" and e["rect"]["x"] > 330 and e["rect"]["width"] < 40 and e["rect"]["y"] > 300][0]

def wheels(els):
    found = sorted([e for e in els if e["type"] == "PickerWheel" and visible(e)], key=lambda e: e["rect"]["x"])
    return [(e, int(re.search(r"\d+", str(e.get("value") or text_of(e))).group())) for e in found]

def turn(wheel, current, target, size):
    x, y = center(wheel)
    distance = (target - current + size // 2) % size - size // 2
    while distance:
        step = max(-2, min(2, distance))
        tap((x, y + step * 32), 0.35)
        distance -= step

def set_time(hour, minute, tries=3):
    for _ in range(tries):
        current = wheels(dump(fresh=True))
        if [value for _, value in current] == [hour, minute]:
            return
        for (wheel, value), target, size in zip(current, (hour, minute), (24, 60)):
            turn(wheel, value, target, size)
    raise RuntimeError(f"the time picker does not reach {hour}:{minute:02}")

def alert_rect(els):
    return R([e for e in els if e["type"] == "Alert"][0])

def alert_crop(els):
    a = alert_rect(els)
    return [a[0] - 12, a[1] - 12, a[2] + 24, a[3] + 24]

def inside_alert(els, typ):
    a = alert_rect(els)
    return [e for e in els if e["type"] == typ and a[1] < e["rect"]["y"] < a[1] + a[3]]

def alert_pair(els, dismiss_key="action_cancel"):
    buttons = inside_alert(els, "Button")
    dismiss = [e for e in buttons if text_of(e) == T(dismiss_key)]
    confirm = [e for e in buttons if text_of(e) != T(dismiss_key)]
    if len(dismiss) != 1 or len(confirm) != 1:
        raise LookupError(f"expected {T(dismiss_key)!r} and one other button, got {[text_of(e) for e in buttons]}")
    return dismiss[0], confirm[0]

def alert_field_ring(els):
    a = alert_rect(els)
    f = R(inside_alert(els, "TextField")[0])
    return pill([a[0] + 15, f[1] - 4, a[2] - 30, f[3] + 8])
