from cap import *
from s_appt import appointment_rows, open_scheduled_today, open_upcoming
from s_biz import header_above, open_row, own_client, rows_list, settings_row

BAR = [0, 54, 402, 110]
DETAILS = [0, 54, 402, 112]

def ending_at(rect, height):
    return [0, rect[1] + rect[3] + 9 - height, 402, height]

def line(e):
    r = R(e)
    return [8, r[1] + 2, 386, r[3] - 4, 14]

def text_button(e):
    r = R(e)
    return pill([r[0] - 5, r[1] - 5, r[2] + 10, r[3] + 10])

def tab_shot(name, index, img):
    shot(name, [0, 790, 402, 84], [pill(R(tab_button(index)))], img)

def dashboard():
    home()
    wait_for(lambda els: appointment_rows(), "today's appointments")
    els, img = look()
    bar = [0, 56, 402, 134]
    shot("appointments-bar", bar, [], img)
    shot("appointments-requests", bar, [pill(R(bar_buttons(els)[0]))], img)
    shot("appointments-new", bar, [pill(R(bar_buttons(els)[-1]))], img)
    row = R(appointment_rows()[0])
    shot("appointments-row", [0, row[1] - 9, 402, 170], [cardring(row)], img)
    tab_shot("tab-dashboard", 0, img)

def appointment_details():
    home()
    complete = R(open_scheduled_today())
    els, img = look()
    shot("appointment-edit", DETAILS, [pill(R(bar_buttons(els)[-1]))], img)
    shot("appointment-no-show", DETAILS, [text_button(button(els, "appointments_details_no_show"))], img)
    shot("appointment-complete", ending_at(complete, 156), [pill(complete)], img)
    home()
    open_upcoming()
    els, img = look()
    shot("appointment-reschedule", DETAILS, [text_button(button(els, "appointments_details_reschedule"))], img)
    tap(button(els, "action_edit"))
    cancel, _ = reveal_button("appointments_edit_cancel", lo=560, hi=700)
    shot("edit-appointment-cancel", ending_at(R(cancel), 166), [pill(R(cancel))], grab())

def business_rows():
    open_tab(1)
    els, img = look()
    def row(key, index=0):
        return R(find(T(f"business_dashboard_{key}"), "Button", els, index=index, ymin=100))
    for name in ("clients", "services", "link", "settings"):
        r = row(name)
        shot(f"business-{name}", band(r, 58), [r + [13]], img)
    team, data = row("employees"), row("data_export")
    shot("business-employees", [0, team[1] - 46, 402, 156], [team + [13]], img)
    shot("business-data-export", [0, data[1] - 58, 402, 118], [data + [13]], img)
    history, rules = row("history"), row("settings", 1)
    appointments = [0, history[1] - 46, 402, 158]
    shot("appointments-history", appointments, [history + [13]], img)
    shot("appointments-settings", appointments, [rules + [13]], img)
    tab_shot("tab-business", 1, img)
    tap(bar_buttons(els)[-1])
    els, img = look()
    create, join = R(button(els, "business_dashboard_switch_create")), R(button(els, "business_dashboard_switch_join"))
    current = R(find(sample().business, "Button", els))
    menu = [create[0] - 6, current[1], create[2] + 12, join[1] + join[3] + 14 - current[1]]
    shot("business-menu-create", menu, [create + [12]], img)
    shot("business-menu-join", menu, [join + [12]], img)

def lists():
    open_row("business_dashboard_clients")
    els, img = look()
    add, contacts = bar_buttons(els)[-1], bar_buttons(els)[-2]
    shot("clients-add", BAR, [pill(R(add))], img)
    shot("clients-import", BAR, [pill(R(contacts))], img)
    client = rows_list()[0]
    shot("clients-row", [0, 54, 402, R(client)[1] + 2 * R(client)[3] + 6 - 54], [line(client)], img)
    tap(own_client())
    els, img = look()
    shot("client-edit", [0, 54, 402, 190], [pill(R(bar_buttons(els)[-1]))], img)
    suspend, els = reveal(lambda els: first(els, lambda e: e["type"] == "Switch"), lo=150, hi=650)
    img = grab()
    suspension = C(img, R(suspend)[1] + 10)
    hint = R(find(T("clients_details_suspend_hint"), "StaticText", els))
    shot("client-suspend", band(union(suspension, hint)), [cardring(suspension)], img)
    tap(bar_buttons()[-1])
    delete, _ = reveal_button("clients_delete_button", lo=560, hi=700)
    shot("edit-client-delete", ending_at(R(delete), 166), [pill(R(delete))], grab())
    open_row("business_dashboard_services")
    els, img = look()
    shot("services-add", BAR, [pill(R(bar_buttons(els)[-1]))], img)
    service = R(find(sample().services[0].name, "Button", els, prefix=True))
    shot("services-row", [0, service[1] - 44, 402, 190], [service + [13]], img)
    open_row("business_dashboard_employees")
    els, img = look()
    shot("employees-add", BAR, [pill(R(bar_buttons(els)[-1]))], img)
    employee = rows_list()[0]
    shot("employees-row", [0, 54, 402, R(employee)[1] + R(employee)[3] + 6 - 54], [line(employee)], img)
    tap(employee)
    suspend, _ = reveal_button("employees_edit_suspend", lo=560, hi=700)
    shot("employee-suspend", ending_at(R(suspend), 140), [pill(R(suspend))], grab())

def settings():
    open_tab(2)
    els, img = look()
    shot("settings-edit", [0, 54, 402, 180], [pill(R(bar_buttons(els)[-1]))], img)
    appearance = C(img, find(T("settings_theme_mode_system"), "StaticText", els)["rect"]["y"] - 30)
    shot("settings-appearance", band(union(header_above(img, appearance), appearance)), [], img)
    tab_shot("tab-settings", 2, img)
    settings_row("settings-notifications", "settings_account_notifications_lable")
    settings_row("settings-change-email", "settings_account_change_email_label")
    settings_row("settings-passkey", "settings_account_passkey_label")
    settings_row("settings-privacy", "settings_privacy_title")
