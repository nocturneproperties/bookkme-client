import cap
from cap import *

STATUS_BAR = ["--time", "9:41", "--batteryState", "discharging", "--batteryLevel", "100", "--wifiBars", "3", "--cellularMode", "active", "--cellularBars", "4"]

def screen(name):
    time.sleep(1)
    _, img = look()
    if sum(bg(img, 300)) < 300 or sum(bg(img.dark, 300)) > 300:
        raise RuntimeError(f"{name}: the app does not follow the capture theme")
    save(img, "landing", cap.LANG, "light", name, [0, 0, 402, 874], [])
    save(img.dark, "landing", cap.LANG, "dark", name, [0, 0, 402, 874], [])
    SAVED.append(name)

def open_row(key):
    relaunch()
    tap(tab_button(1))
    tap(find(T(key), "Button", ymin=100))

def clean_status_bar():
    subprocess.run(["xcrun", "simctl", "status_bar", DEV, "override", *STATUS_BAR], check=True)

def team():
    clean_status_bar()
    open_row("business_dashboard_employees")
    screen("team")

def features():
    clean_status_bar()
    relaunch()
    screen("appointments")
    tap(bar_buttons()[0])
    screen("requests")
    for name, key in (("clients", "business_dashboard_clients"), ("services", "business_dashboard_services")):
        open_row(key)
        screen(name)
    team()
    relaunch()
    tap(tab_button(1))
    tap(bar_buttons()[-1])
    screen("businesses")
