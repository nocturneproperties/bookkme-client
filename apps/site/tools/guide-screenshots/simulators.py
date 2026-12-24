import json, subprocess
from drv import BUNDLE, simctl

NAME = "BookkMe Guides"
DEVICE_TYPE = "com.apple.CoreSimulator.SimDeviceType.iPhone-17"
STATUS_BAR = ["--time", "9:41", "--batteryState", "discharging", "--batteryLevel", "100", "--wifiBars", "3", "--cellularMode", "active", "--cellularBars", "4"]


def ready(app):
    udid = existing() or simctl("create", NAME, DEVICE_TYPE).strip()
    simctl("bootstatus", udid, "-b")
    if app:
        simctl("install", udid, app)
    elif not is_installed(udid):
        raise SystemExit(f"{NAME!r} has no dev app: pass --app \"<path>/BookkMe Dev.app\" once")
    simctl("privacy", udid, "grant", "contacts", BUNDLE)
    simctl("status_bar", udid, "override", *STATUS_BAR)
    return udid


def existing():
    devices = json.loads(simctl("list", "devices", "available", "-j"))["devices"]
    return next((d["udid"] for group in devices.values() for d in group if d["name"] == NAME), None)


def is_installed(udid):
    return subprocess.run(["xcrun", "simctl", "get_app_container", udid, BUNDLE], capture_output=True).returncode == 0


def forget_session(udid):
    subprocess.run(["xcrun", "simctl", "terminate", udid, BUNDLE], capture_output=True)
    data = simctl("get_app_container", udid, BUNDLE, "data").strip()
    if "/CoreSimulator/Devices/" + udid not in data:
        raise RuntimeError(f"unexpected app container {data!r}")
    subprocess.run(["find", data, "-mindepth", "2", "-maxdepth", "2", "-not", "-name", ".*", "-exec", "rm", "-rf", "{}", "+"], check=True)
