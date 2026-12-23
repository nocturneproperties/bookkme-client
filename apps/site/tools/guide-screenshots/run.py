import argparse, importlib, sys, time, traceback
import cap

SECTIONS = [
    "s_appt.calendar", "s_appt.create", "s_appt.request", "s_appt.past", "s_appt.future",
    "s_biz.history", "s_biz.rules", "s_biz.settings_screen", "s_biz.link", "s_biz.export", "s_biz.menu",
    "s_biz.clients", "s_biz.services", "s_biz.team", "s_biz.account", "s_biz.settings_rows",
]

def languages(value):
    chosen = value.split(",")
    if not set(chosen) <= {"en", "uk", "pl"}:
        raise argparse.ArgumentTypeError(f"unknown language in {value!r}")
    return chosen

parser = argparse.ArgumentParser(description="Capture the business guide screenshots in light and dark")
parser.add_argument("--lang", type=languages, default="en,uk,pl", help="comma-separated: en,uk,pl")
parser.add_argument("sections", nargs="*", default=SECTIONS)
options = parser.parse_args()

failed = []
for language in options.lang:
    cap.setup(language)
    cap.follow_system_theme()
    for section in options.sections:
        module, function = section.split(".")
        started, saved = time.time(), len(cap.SAVED)
        try:
            getattr(importlib.import_module(module), function)()
            result = f"{len(cap.SAVED) - saved} screenshots"
        except Exception:
            traceback.print_exc()
            failed.append(f"{language}:{section}")
            result = "FAILED"
        print(f"{language} {section:24} {time.time() - started:4.0f}s {result}", flush=True)
if failed:
    sys.exit("Failed: " + " ".join(failed))
