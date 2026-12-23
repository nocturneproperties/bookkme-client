import argparse, datetime, os, subprocess, sys, time, uuid
import cap, drv
from cap import T
from demo_api import DemoUser, decode, text

ENGLISH_CLIENTS = [
    ("Emma", "Collins"), ("Lucas", "Moreau"), ("Mia", "Novak"), ("James", "Carter"), ("Sofia", "Rossi"),
    ("Daniel", "Weber"), ("Grace", "Miller"), ("Leo", "Andersson"), ("Olivia", "Bennett"), ("Noah", "Fischer"),
]

SAMPLES = {
    "en": {
        "business": "Studio Lina",
        "second_business": "Move Studio",
        "owner": ("Lina", "Koval", "Hair stylist"),
        "team": [
            ("Marta", "Bondar", "Nail technician"), ("Sofia", "Marchenko", "Colorist"), ("Anna", "Shevchenko", "Makeup artist"),
            ("Andrii", "Moroz", "Barber"), ("Lesia", "Danyliuk", "Brow artist"), ("Maksym", "Petrenko", "Massage therapist"),
        ],
        "clients": ENGLISH_CLIENTS,
        "services": [("Hair", "Coloring", "PT2H", 80), ("Hair", "Blow-dry", "PT30M", 25), ("Nails", "Gel polish", "PT1H15M", 45)],
    },
    "uk": {
        "business": "Студія «Ліна»",
        "second_business": "Студія «Рух»",
        "owner": ("Ліна", "Коваль", "Перукарка"),
        "team": [
            ("Марта", "Бондар", "Майстриня манікюру"), ("Софія", "Марченко", "Колористка"), ("Анна", "Шевченко", "Візажистка"),
            ("Андрій", "Мороз", "Барбер"), ("Леся", "Данилюк", "Майстриня брів"), ("Максим", "Петренко", "Масажист"),
        ],
        "clients": None,
        "services": [("Волосся", "Фарбування", "PT2H", 1800), ("Волосся", "Укладання", "PT30M", 600), ("Нігті", "Покриття гель-лаком", "PT1H15M", 900)],
    },
    "pl": {
        "business": "Studio „Lina”",
        "second_business": "Studio „Ruch”",
        "owner": ("Lina", "Kowalska", "Fryzjerka"),
        "team": [
            ("Marta", "Nowak", "Stylistka paznokci"), ("Zofia", "Jankowska", "Kolorystka"), ("Anna", "Wiśniewska", "Wizażystka"),
            ("Adam", "Mazur", "Barber"), ("Lena", "Dąbrowska", "Stylistka brwi"), ("Michał", "Wójcik", "Masażysta"),
        ],
        "clients": None,
        "services": [("Włosy", "Koloryzacja", "PT2H", 250), ("Włosy", "Modelowanie", "PT30M", 80), ("Paznokcie", "Manicure hybrydowy", "PT1H15M", 150)],
    },
}


def prepare(lang, app):
    cap.setup(lang)
    sample = SAMPLES[lang]
    reinstall(app)
    start_demo(lang)
    team = [DemoUser(lang, name, last_name) for name, last_name, _ in sample["team"]]
    for member in team:
        member.join(invite_code())
    manager = team[0]
    main, second = businesses_of(manager)
    grant_editing(" ".join(sample["team"][0][:2]))
    fill(manager, main, sample)
    manager.rename_business(second, sample["second_business"])
    join_business(manager.invite(second), sample["second_business"])
    open_business(sample["business"])


def reinstall(app):
    subprocess.run(["xcrun", "simctl", "uninstall", drv.DEV, drv.BUNDLE], check=True)
    subprocess.run(["xcrun", "simctl", "install", drv.DEV, app], check=True)


def start_demo(lang):
    drv.launch(lang)
    drv.tap(waited(lambda els: drv.first(els, lambda e: e["type"] == "Button" and drv.text_of(e).startswith(T("sign_in_demo_button")))), 1)
    kind = drv.find(T("demo_business_kind"), "StaticText")
    drv.tap((200, drv.center(kind)[1]), 1)
    drv.tap(drv.find(T("demo_business_kind_beauty")), 1)
    drv.tap(drv.first(drv.dump(), lambda e: e["type"] == "Switch" and e["rect"]["width"] < 80))
    drv.tap(drv.find(T("demo_start_button"), "Button"))
    skip_notifications()


def skip_notifications():
    waited(skip_button)
    drv.drag(200, 700, 200, 250)
    drv.tap(skip_button(drv.dump(fresh=True)), 1)
    waited(lambda els: None if skip_button(els) else True)


def skip_button(els):
    return drv.first(els, lambda e: e["type"] == "Button" and drv.text_of(e) == T("dashboard_onboarding_notifications_skip"))


def waited(pick, seconds=30):
    deadline = time.time() + seconds
    while time.time() < deadline:
        element = pick(drv.dump(fresh=True))
        if element is not None:
            return element
        time.sleep(0.5)
    raise LookupError("the screen did not open")


def open_business_row(key):
    cap.relaunch()
    drv.tap(cap.tab_button(1))
    drv.tap(drv.find(T(key), "Button", ymin=100), 1)


def invite_code():
    open_business_row("business_dashboard_employees")
    drv.tap(cap.bar_buttons()[-1], 1)
    drv.tap(cap.button(drv.dump(), "employees_invite_generate_button"))
    waited(lambda els: drv.first(els, lambda e: drv.text_of(e) == T("employees_invite_code_copied")))
    return subprocess.run(["xcrun", "simctl", "pbpaste", drv.DEV], capture_output=True, text=True, check=True).stdout.strip()


def businesses_of(member, seconds=30):
    deadline = time.time() + seconds
    while time.time() < deadline:
        mine = [decode(business) for business in decode(member.call("GET", "/business/mine")).get(2, [])]
        employee_view = [b for b in mine if not owns(b)]
        own = [b for b in mine if owns(b)]
        if employee_view and own:
            return text(employee_view[0], 1), text(own[0], 1)
        time.sleep(1)
    raise LookupError("the sample business was not created")


def owns(business):
    return decode(decode(business[10][0])[1][0])[2][0] == 1


def grant_editing(full_name):
    open_business_row("business_dashboard_employees")
    drv.tap(waited(lambda els: drv.first(els, lambda e: e["type"] == "Button" and drv.text_of(e).startswith(full_name))), 1)
    for resource in ("business", "employees", "clients", "services"):
        switch, _ = drv.reveal(lambda els: editing_switch(els, resource), 200, 600)
        x, y, width, height = cap.R(switch)
        drv.tap((x + width - 50, y + height / 2))
    drv.tap(cap.bar_buttons()[-1], 2)


def editing_switch(els, resource):
    header = drv.first(els, lambda e: e["type"] == "StaticText" and e["rect"]["x"] < 60 and drv.text_of(e) == T(f"employees_edit_permission_{resource}") and e["rect"]["y"] > 110)
    if header is None:
        return None
    return drv.first(els, lambda e: e["type"] == "Switch" and e["rect"]["width"] == 370 and drv.text_of(e) == T("employees_edit_permission_update") and e["rect"]["y"] > header["rect"]["y"])


def fill(manager, business, sample):
    manager.rename_business(business, sample["business"])
    label_team(manager, business, sample)
    rename_clients(manager, business, sample["clients"])
    add_services(manager, business, sample["services"])


def label_team(manager, business, sample):
    labels = {f"{name} {last_name}": label for name, last_name, label in sample["team"]}
    for employee in manager.employees(business):
        name, last_name = text(employee, 3), text(employee, 4) if 4 in employee else ""
        label = labels.get(f"{name} {last_name}")
        if label is None:
            name, last_name, label = sample["owner"]
        manager.call("PUT", f"/business/{business}/employee/{text(employee, 1)}", {
            1: employee[1], 2: employee[2], 3: name, 4: last_name, 5: employee.get(5), 6: employee.get(6),
            8: employee.get(8), 9: employee[9], 13: label,
        })


def rename_clients(manager, business, names):
    if names is None:
        return
    for client, (name, last_name) in zip(manager.clients(business), names):
        manager.call("PATCH", f"/business/{business}/clients/{text(client, 1)}", {
            1: client[1], 2: name, 3: last_name, 5: f"{name}.{last_name}@example.com".lower(),
        })


def add_services(manager, business, services):
    stored = manager.services(business)
    groups = {text(decode(service[3][0]), 3): service[3][0] for service in stored}
    currency = text(stored[0], 6).split()[0]
    for group, name, duration, price in services:
        manager.call("POST", f"/business/{business}/service", {
            1: str(uuid.uuid4()), 2: business, 3: groups[group], 4: name, 5: duration, 6: f"{currency} {price}.00", 7: 1,
            8: datetime.datetime.now(datetime.timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ"),
        })


def join_business(code, name):
    open_switcher()
    drv.tap(drv.find(T("business_dashboard_switch_join"), "Button"), 1)
    drv.tap(cap.inside_alert(drv.dump(), "TextField")[0], 1)
    drv.run("io", "text", code)
    waited(lambda els: drv.first(els, lambda e: e["type"] == "TextField" and e.get("value") == code))
    drv.tap(cap.alert_pair(drv.dump(fresh=True))[1], 3)
    open_switcher()
    drv.find(name, "Button")


def open_switcher():
    cap.relaunch()
    drv.tap(cap.tab_button(1))
    drv.tap(cap.bar_buttons()[-1], 1)


def open_business(name):
    open_switcher()
    drv.tap(drv.find(name, "Button"), 3)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="Sign the simulator in to a demo business with sample data in one language")
    parser.add_argument("lang", choices=sorted(SAMPLES))
    parser.add_argument("app", type=os.path.abspath, help="path to the built BookkMe Dev.app")
    options = parser.parse_args()
    prepare(options.lang, options.app)
    print(f"{options.lang}: ready")
