import datetime, re
import drv
from concurrent.futures import ThreadPoolExecutor
from api import email_of
from drv import *
from samples import SAMPLES
from simulators import forget_session

LANG = "en"
SAVED = []
_writer = ThreadPoolExecutor(4)
_writes = []

def setup(lang):
    global LANG
    LANG = lang
    SAVED.clear()

def sample():
    return SAMPLES[LANG]

def T(key):
    return strings(LANG)[key]

def open_app(person=None):
    first_name, last_name = (person or sample().owner)[:2]
    launch(LANG, email_of(first_name, last_name))
    wait_for(lambda els: tab_button(0), "the dashboard")
    follow_system_theme()
    if person in (None, sample().owner):
        skip_notifications()

def open_signed_out():
    forget_session(drv.DEVICE)
    launch(LANG)
    wait_for(lambda els: demo_offer(), "the sign-in screen")

def switch_account(person):
    forget_session(drv.DEVICE)
    open_app(person)

def demo_offer():
    return first(dump(), lambda e: e["type"] == "Button" and text_of(e).startswith(T("sign_in_demo_button")))

def start_demo():
    tap(demo_offer())
    tap(wait_for(lambda els: first(els, lambda e: e["type"] == "Switch" and e["rect"]["width"] < 80), "the legal switch"))
    tap(wait_for(lambda els: first(els, lambda e: e["type"] == "Button" and text_of(e) == T("demo_start_button")), "the start button"))
    wait_for(lambda els: tab_button(0), "the dashboard")

def follow_system_theme():
    tap(tab_button(2))
    label = wait_for(lambda els: first(els, lambda e: e["type"] == "StaticText" and text_of(e) == T("settings_theme_mode_system")), "the theme choice")
    tap((center(label)[0], label["rect"]["y"] - 30))
    tap(tab_button(0))

def skip_notifications():
    skip = first(dump(), lambda e: e["type"] == "Button" and text_of(e) == T("dashboard_onboarding_notifications_skip"))
    if skip is not None:
        tap(skip)

def home():
    for _ in range(8):
        els = dump()
        if any(e["type"] == "Alert" for e in els):
            tap(dismissing_button(els))
        elif first(els, is_sheet_handle) is not None:
            close_sheet(els)
        elif at_root(els):
            tap(tab_button(0))
            scroll_to_top()
            open_day(datetime.date.today())
            return
        else:
            back()
    raise RuntimeError(f"no way back to the dashboard in {LANG!r}")

def is_sheet_handle(e):
    return e["type"] == "Grabber" or (e["type"] == "Button" and text_of(e) == T("action_cancel") and e["rect"]["x"] < 40)

def close_sheet(els):
    handle = first(els, is_sheet_handle)
    if handle["type"] == "Grabber":
        x, y = center(handle)
        drag(x, y, x, 860)
    else:
        tap(handle)

def dismissing_button(els):
    labels = {T(key) for key in ("action_cancel", "action_ignore")}
    return next(e for e in inside_alert(els, "Button") if text_of(e) in labels)

def at_root(els):
    return tab_button(0) is not None and not has_back(els)

def has_back(els):
    return any(e["type"] == "Button" and e["rect"]["x"] < 30 and 60 <= e["rect"]["y"] <= 72 and e["rect"]["width"] <= 48 for e in els)

def open_tab(index):
    home()
    tap(tab_button(index))
    scroll_to_top()

def days(els):
    return sorted([e for e in els if e["type"] == "Button" and e["rect"]["y"] == 124 and e["rect"]["height"] > 50 and visible(e)], key=lambda e: e["rect"]["x"])

def open_day(day):
    for _ in range(3):
        shown = days(dump())
        if not shown:
            return
        week_start = day - datetime.timedelta(days=day.weekday())
        if day_number(dump(), shown[0]) == str(week_start.day):
            tap(shown[day.weekday()])
            return
        drag(330, 150, 70, 150) if day > datetime.date.today() else drag(70, 150, 330, 150)
    raise LookupError(f"the week of {day} did not open")

def day_number(els, cell):
    left = cell["rect"]["x"]
    return text_of(first(els, lambda e: left <= e["rect"]["x"] < left + cell["rect"]["width"] and 150 < e["rect"]["y"] < 175))

TABS = ("dashboard_item_home", "dashboard_item_business", "dashboard_item_settings")

def tab_button(index):
    return first(dump(), lambda e: e["type"] == "Button" and e["rect"]["y"] > 780 and e["rect"]["width"] < 130 and text_of(e) == T(TABS[index]))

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

def field_beside(els, label_key):
    label = first(els, lambda e: e["type"] == "StaticText" and text_of(e) == T(label_key))
    return label and first(tf(els), lambda e: abs(e["rect"]["y"] - label["rect"]["y"]) < 10)

def switch_below(els, header_key):
    header = first(els, lambda e: e["type"] == "StaticText" and e["rect"]["width"] == 370 and text_of(e) == T(header_key))
    if header is None:
        return None
    return first(els, lambda e: e["type"] == "Switch" and e["rect"]["width"] == 370 and e["rect"]["y"] > header["rect"]["y"])

def row_of(els, label_key):
    label = first(els, lambda e: e["type"] == "StaticText" and e["rect"]["width"] < 370 and text_of(e) == T(label_key))
    if label is None:
        raise LookupError(f"no row {T(label_key)!r}")
    y = center(label)[1]
    rows = [R(e) for e in els if e["rect"]["x"] == 16 and e["rect"]["width"] == 370 and e["rect"]["height"] >= 44]
    return min((r for r in rows if r[1] <= y <= r[1] + r[3]), key=lambda r: r[3])

def with_header(row):
    return [row[0], row[1] - 40, row[2], row[3] + 40]

def inside_ring(row):
    return [24, row[1] + 7, 354, row[3] - 14, 14]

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

def grab(quiet=QUIET_MS):
    show_theme("light", quiet)
    img = raw()
    show_theme("dark", quiet)
    img.dark = raw()
    show_theme("light")
    return img

def look():
    return dump(fresh=True), grab()

def shot(name, crop, rings, img):
    if sum(bg(img, crop[1] + 2)) < 300 or sum(bg(img.dark, crop[1] + 2)) > 300:
        raise RuntimeError(f"{name}: the app does not follow the capture theme")
    crop = trim_top(img, crop)
    write(img, "business", name, crop, rings)

def write(img, audience, name, crop, rings):
    for theme, image in (("light", img), ("dark", img.dark)):
        _writes.append(_writer.submit(save, image, audience, LANG, theme, name, crop, rings))
    SAVED.append(name)

def finish_writing():
    while _writes:
        _writes.pop().result()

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

def alert_rect(els):
    return R([e for e in els if e["type"] == "Alert"][0])

def alert_crop(els):
    a = alert_rect(els)
    return [a[0] - 12, a[1] - 12, a[2] + 24, a[3] + 24]

def inside_alert(els, typ):
    alert = next(position for position, e in enumerate(els) if e["type"] == "Alert")
    x, y, width, height = R(els[alert])
    return [
        e for e in els[alert:]
        if e["type"] == typ and x < e["rect"]["x"] < x + width and y < e["rect"]["y"] < y + height
    ]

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
