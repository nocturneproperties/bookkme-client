import argparse, importlib, sys, time, traceback
import accounts, cap, drv, simulators

SECTIONS = [
    "s_appt.calendar", "s_appt.create", "s_appt.request", "s_appt.past", "s_appt.future",
    "s_biz.history", "s_biz.rules", "s_biz.settings_screen", "s_biz.link", "s_biz.export", "s_biz.menu",
    "s_biz.clients", "s_biz.services", "s_biz.team", "s_biz.account", "s_biz.settings_rows",
    "s_places.dashboard", "s_places.appointment_details", "s_places.business_rows", "s_places.lists", "s_places.settings",
    "s_landing.features",
    "s_start.sign_in", "s_start.first_steps", "s_start.demo",
]
LANGUAGES = ("en", "uk", "pl")


def languages(value):
    chosen = value.split(",")
    if not set(chosen) <= set(LANGUAGES):
        raise argparse.ArgumentTypeError(f"unknown language in {value!r}")
    return chosen


def capture(language, sections):
    started = time.time()
    accounts.prepare(language)
    cap.setup(language)
    cap.switch_account(cap.sample().owner)
    print(f"{language} {'signed in':24} {time.time() - started:5.1f}s", flush=True)
    failed = [f"{language}:{section}" for section in sections if not captured(language, section)]
    print(f"{language} {'total':24} {time.time() - started:5.1f}s {len(cap.SAVED)} screenshots", flush=True)
    return failed


def captured(language, section):
    module, function = section.split(".")
    started, saved = time.time(), len(cap.SAVED)
    try:
        getattr(importlib.import_module(module), function)()
        cap.finish_writing()
    except Exception:
        traceback.print_exc()
        print(f"{language} {section:24} {time.time() - started:5.1f}s FAILED", flush=True)
        cap.switch_account(cap.sample().owner)
        return False
    print(f"{language} {section:24} {time.time() - started:5.1f}s {len(cap.SAVED) - saved} screenshots", flush=True)
    return True


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="Capture the business guide and landing screenshots in light and dark")
    parser.add_argument("--lang", type=languages, default=list(LANGUAGES), help="comma-separated: en,uk,pl")
    parser.add_argument("--app", help="path to a built BookkMe Dev.app to install first")
    parser.add_argument("sections", nargs="*", metavar="section", help="all of them by default")
    options = parser.parse_args()
    unknown = set(options.sections) - set(SECTIONS)
    if unknown:
        parser.error("unknown section: " + " ".join(sorted(unknown)))
    sections = [section for section in SECTIONS if section in options.sections or not options.sections]
    drv.use_simulator(simulators.ready(options.app))
    failed = [section for language in options.lang for section in capture(language, sections)]
    if failed:
        sys.exit("Failed: " + " ".join(failed))
