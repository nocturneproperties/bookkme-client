from cap import *

STATUS_BAR_FADE_MS = 700

def screen(name):
    img = grab(STATUS_BAR_FADE_MS)
    if sum(bg(img, 300)) < 300 or sum(bg(img.dark, 300)) > 300:
        raise RuntimeError(f"{name}: the app does not follow the capture theme")
    write(img, "landing", name, [0, 0, 402, 874], [])

def open_row(key):
    open_tab(1)
    tap(find(T(key), "Button", ymin=100))

def features():
    home()
    screen("appointments")
    tap(bar_buttons()[0])
    screen("requests")
    for name in ("clients", "services", "employees"):
        open_row(f"business_dashboard_{name}")
        screen("team" if name == "employees" else name)
    open_tab(1)
    tap(bar_buttons()[-1])
    screen("businesses")
