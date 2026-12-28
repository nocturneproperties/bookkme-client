from cap import *

def business_tab():
    open_tab(1)

def open_row(key, index=0):
    business_tab()
    tap(find(T(key), "Button", index=index, ymin=100))

def toggles(els):
    return sorted([e for e in els if e["type"] == "Switch" and e["rect"]["width"] == 63 and 100 < e["rect"]["y"] < 790], key=lambda e: e["rect"]["y"])

def history():
    open_row("business_dashboard_history")
    els, img = look()
    search = [e for e in els if e["type"] == "SearchField"][0]
    chips = [e for e in els if e["type"] == "StaticText" and 185 <= e["rect"]["y"] <= 195 and e["rect"]["height"] < 25]
    crop = [0, 58, 402, 222 - 58 + 6]
    shot("history-search", crop, [pill(R(search))], img)
    status = sorted(chips, key=lambda e: e["rect"]["x"])[0]
    appointments = sorted([e for e in els if e["type"] == "Button" and e["rect"]["width"] == 402 and e["rect"]["x"] == 0 and 200 < e["rect"]["y"] < 790], key=lambda e: e["rect"]["y"])
    a = R(appointments[0])
    shot("history-open", [0, a[1] - 6, 402, a[3] + 12], [[8, a[1] + 2, 386, a[3] - 4, 16]], img)
    tap(status)
    els = dump()
    tap(button(els, "appointments_status_completed"))
    els, img = look()
    completed, apply = button(els, "appointments_status_completed"), button(els, "appointments_history_filter_apply")
    grabber = first(els, lambda e: e["type"] == "Grabber")
    top = R(grabber)[1] - 4
    bottom = R(apply)[1] + R(apply)[3] + 10
    shot("history-status", [8, top, 386, bottom - top], [cardring(R(completed)), pill(R(apply))], img)
    tap(apply)
    els, img = look()
    clear = [e for e in els if e["type"] == "Button" and e["rect"]["width"] <= 12 and 185 < e["rect"]["y"] < 200][0]
    c = R(clear)
    shot("history-clear", crop, [pill([16, 182, c[0] + c[2] + 10 - 16, 30])], img)
    tap(clear)

def rules():
    open_row("business_dashboard_settings", 1)
    els, img = look()
    rule_switch("rules-auto-approve", "appointments_settings_automatic_approval", els, img, with_header)
    rule_field("rules-window", "appointments_settings_booking_limit", els, img)
    rule_field("rules-notice", "appointments_settings_min_notice", els, img)
    rule_switch("rules-pause", "appointments_settings_pause_online_booking", els, img)
    bar_shot("rules-save", els, img)
    reveal(lambda els: header(els, "appointments_settings_note_header"), lo=130, hi=200)
    els, img = look()
    note = C(img, R(field_below(els, "appointments_settings_note_header"))[1] + 20)
    shot("rules-note", band(with_header(note)), [cardring(note)], img)
    rule_field("rules-buffer", "appointments_settings_minimal_break", els, img, with_header)
    rule_switch("rules-auto-complete", "appointments_settings_automatic_completion", els, img)
    reveal(lambda els: header(els, "appointments_settings_reminders_header"), lo=130, hi=500)
    els, img = look()
    times = union(*[row_of(els, f"appointments_settings_reminder_{time}") for time in ("one_hour", "two_hours", "one_day", "two_days")])
    shot("rules-reminders", band(with_header(times)), [cardring(times)], img)

def rule_switch(name, label_key, els, img, crop=lambda row: row):
    row = row_of(els, label_key)
    toggle = first(toggles(els), lambda e: row[1] <= center(e)[1] <= row[1] + row[3])
    shot(name, band(crop(row), 0), [pill(R(toggle))], img)

def rule_field(name, label_key, els, img, crop=lambda row: row):
    row = row_of(els, label_key)
    shot(name, band(crop(row), 0), [inside_ring(row)], img)

def header(els, key):
    return first(els, lambda e: e["type"] == "StaticText" and e["rect"]["width"] == 370 and text_of(e) == T(key))

def header_above(img, card_rect):
    return [16, card_rect[1] - 40, 370, 40]

def settings_screen():
    open_row("business_dashboard_settings")
    els, img = look()
    f = tf(els)
    name = C(img, R(f[0])[1] + 10)
    desc = C(img, R(f[1])[1] + 20)
    shot("business-name", band(union(header_above(img, name), desc)), [cardring(name), cardring(desc)], img)
    bar_shot("business-settings-save", els, img)
    day, els = reveal(lambda els: first(els, lambda e: e["type"] == "Button" and 38 <= e["rect"]["width"] <= 42 and 38 <= e["rect"]["height"] <= 42), lo=200, hi=300, direction=1)
    tap(day)
    els, img = look()
    day = first(els, lambda e: e["type"] == "Button" and 38 <= e["rect"]["width"] <= 42 and e["rect"]["height"] >= 38)
    add_block = first(els, lambda e: e["type"] == "Button" and text_of(e) == T("schedule_add_working_time"))
    schedule = C(img, R(day)[1] + 20)
    crop = band(union(header_above(img, schedule), R(add_block)))
    d = R(day); shot("work-hours-day", crop, [[d[0] - 3, d[1] - 3, d[2] + 6, d[3] + 6, d[3] / 2 + 6]], img)
    switch = [e for e in els if e["type"] == "Switch" and e["rect"]["width"] == 63][0]
    times = [e for e in els if e["type"] == "TextField" and e["rect"]["height"] == 46]
    shot("work-hours-times", crop, [pill(R(switch)), pill(union(*[R(t) for t in times]))], img)
    shot("work-hours-week", crop, [pill([24, R(day)[1] - 6, 354, R(day)[3] + 12])], img)
    off, els = reveal_button("schedule_add_day_off", lo=300, hi=600)
    img = grab()
    card = C(img, R(off)[1] + 20)
    card = [16, card[1], 370, R(off)[1] + R(off)[3] - card[1]] if card[3] < R(off)[3] + 10 else card
    shot("work-hours-days-off", band(union(header_above(img, card), card)), [cardring(card)], img)
    special, els = reveal_button("schedule_add_extra_work_day", lo=300, hi=600)
    img = grab()
    card = C(img, R(special)[1] + 20)
    shot("work-hours-special", band(union(header_above(img, card), card)), [cardring(card)], img)
    coords, els = reveal(lambda els: field_below(els, "business_settings_coordinates_label"), lo=300, hi=500)
    img = grab()
    f = [e for e in tf(els) if e["rect"]["y"] < R(coords)[1]]
    address = C(img, R(f[-1])[1] + 10)
    cc = C(img, R(coords)[1] + 10)
    shot("business-address", band(union(header_above(img, address), cc)), [cardring(address), cardring(cc)], img)
    contact, els = reveal(lambda els: field_below(els, "business_settings_contacts_title"), lo=200, hi=300)
    img = grab()
    contacts = C(img, R(contact)[1] + 10)
    shot("business-contacts", band(union(header_above(img, contacts), contacts)), [cardring(contacts)], img)
    currency_field, els = reveal(lambda els: field_beside(els, "business_settings_currency_title"), lo=300, hi=500)
    img = grab()
    currency = C(img, R(currency_field)[1] + 10)
    shot("business-currency", band(currency), [cardring(currency)], img)
    retention_field, els = reveal(lambda els: field_below(els, "business_settings_retention_title"), lo=300, hi=600)
    img = grab()
    retention = C(img, R(retention_field)[1] + 10)
    shot("business-retention", band(union(header_above(img, retention), retention)), [cardring(retention)], img)

def link():
    open_row("business_dashboard_link")
    els, img = look()
    field = tf(els)[0]
    card = C(img, R(field)[1] + 10)
    crop = band(union(header_above(img, card), card))
    shot("link-name", crop, [cardring(card)], img)
    share = [e for e in els if e["type"] == "Button" and abs(e["rect"]["y"] - R(field)[1]) < 6 and e["rect"]["x"] > 250][0]
    s = R(share)
    shot("link-share", crop, [pill([s[0] - 6, s[1] - 6, s[2] + 12, s[3] + 12])], img)
    bar_shot("link-save", els, img)

def export():
    open_row("business_dashboard_data_export")
    els, img = look()
    b = R(button(els, "business_export_request"))
    shot("business-export-request", band(b), [pill(b)], img)

def menu():
    business_tab()
    for key, prefix in (("business_dashboard_switch_create", "create-business"), ("business_dashboard_switch_join", "join-business")):
        tap(bar_buttons()[-1])
        tap(find(T(key), "Button"))
        els, img = look()
        dismiss, confirm = alert_pair(els)
        shot(f"{prefix}-name", alert_crop(els), [alert_field_ring(els)], img)
        shot(f"{prefix}-submit", alert_crop(els), [pill(R(confirm))], img)
        tap(dismiss)

def clients():
    open_row("business_dashboard_clients")
    tap(bar_buttons()[-1])
    els, img = look()
    f = tf(els)
    names = C(img, R(f[0])[1] + 10)
    contacts = C(img, R(f[2])[1] + 10)
    shot("client-name", band(names), [cardring(names)], img)
    shot("client-contacts", band(contacts), [cardring(contacts)], img)
    bar_shot("client-create", els, img)
    back()
    tap(own_client())
    tap(bar_buttons()[-1])
    els, img = look()
    f = tf(els)
    names = C(img, R(f[0])[1] + 10)
    note = C(img, R(f[-1])[1] + 20)
    shot("client-edit-fields", band(union(names, note)), [cardring(names), cardring(C(img, R(f[2])[1] + 10)), cardring(note)], img)
    bar_shot("client-edit-save", els, img)
    tap(button(els, "clients_delete_button"))
    els, img = look()
    dismiss, confirm = alert_pair(els)
    shot("client-delete-confirm", alert_crop(els), [pill(R(confirm))], img)
    tap(dismiss)
    back()
    back()
    tell("contacts", people=[[*person, f"+4477009001{n:02}"] for n, person in enumerate(sample().contacts, 10)])
    tap(bar_buttons()[-2])
    els = dump()
    contacts = sorted([e for e in els if e["type"] == "StaticText" and e["rect"]["x"] == 16 and e["rect"]["height"] == 52], key=lambda e: e["rect"]["y"])
    tap(contacts[0])
    tap(contacts[3])
    els, img = look()
    search = [e for e in els if e["type"] == "SearchField"][0]
    r0 = R(contacts[0])
    shot("import-pick", [0, R(search)[1] - 8, 402, R(contacts[-1])[1] + 52 + 8 - R(search)[1] + 8], [[8, r0[1] + 2, 386, 48, 14], [8, R(contacts[3])[1] + 2, 386, 48, 14]], img)
    bar_shot("import-select", els, img)

def own_client():
    names = {" ".join(client) for client in sample().clients}
    return next(row for row in rows_list() if text_of(row) in names)

def rows_list():
    return sorted([e for e in dump() if e["type"] == "Button" and e["rect"]["x"] == 0 and e["rect"]["width"] == 402 and 160 < e["rect"]["y"] < 790], key=lambda e: e["rect"]["y"])

def services():
    open_row("business_dashboard_services")
    tap(bar_buttons()[-1])
    els, img = look()
    f = tf(els)
    card = C(img, R(f[0])[1] + 10)
    shot("service-group", band(card), [rowring(f[1])], img)
    shot("service-name", band(card), [rowring(f[0])], img)
    dp = C(img, R(f[2])[1] + 10)
    shot("service-duration-price", band(dp), [cardring(dp)], img)
    switch = [e for e in els if e["type"] == "Switch" and e["rect"]["width"] == 63][0]
    vis = C(img, R(switch)[1] + 10)
    shot("service-visible", band(vis), [pill(R(switch))], img)
    add_employee = button(els, "services_employees_add")
    provided = C(img, R(add_employee)[1] + 10)
    shot("service-provided", band(union(header_above(img, provided), provided)), [cardring(provided)], img)
    bar_shot("service-create", els, img)
    back()
    tap(find(sample().services[3].name, "Button", prefix=True))
    els, img = look()
    switch = [e for e in els if e["type"] == "Switch" and e["rect"]["width"] == 63][0]
    add_employee, delete = button(els, "services_employees_add"), button(els, "services_delete_button")
    provided = C(img, R(add_employee)[1] + 10)
    vis = C(img, R(switch)[1] + 10)
    names, numbers = C(img, R(tf(els)[0])[1] + 10), C(img, R(tf(els)[2])[1] + 10)
    shot("service-edit-fields", band(union(names, provided)), [cardring(c) for c in (names, numbers, vis, provided)], img)
    bar_shot("service-edit-save", els, img)
    shot("service-delete", band(R(delete)), [cardring(R(delete))], img)

def team():
    open_row("business_dashboard_employees")
    tap(bar_buttons()[-1])
    els, img = look()
    g = R(button(els, "employees_invite_generate_button"))
    shot("invite-generate", band(g), [cardring(g)], img)
    back()
    tap(rows_list()[0])
    els, img = look()
    f = tf(els)
    label = C(img, R(f[0])[1] + 10)
    schedule = C(img, R(f[1])[1] + 10)
    crop = band(union(label, schedule))
    shot("employee-label", crop, [cardring(label)], img)
    shot("employee-schedule", crop, [cardring(schedule)], img)
    bar_shot("employee-save", els, img)
    off, els = reveal_button("schedule_add_day_off", lo=260, hi=360)
    special = first(els, lambda e: e["type"] == "Button" and text_of(e) == T("schedule_add_extra_work_day"))
    img = grab()
    c1 = C(img, R(off)[1] + 10)
    c2 = C(img, R(special)[1] + 10)
    shot("employee-days-off", band(union(header_above(img, c1), c2)), [cardring(c1), cardring(c2)], img)
    add_service, els = reveal_button("employees_edit_services_add", lo=300, hi=650)
    img = grab()
    services_card = C(img, R(add_service)[1] + 10)
    shot("employee-services", band(union(header_above(img, services_card), services_card)), [cardring(services_card)], img)
    permission, els = reveal(lambda els: first(els, lambda e: e["type"] == "Switch" and e["rect"]["width"] == 370), lo=200, hi=400)
    img = grab()
    perms = C(img, R(permission)[1] + 10)
    shot("employee-permissions", band(union(header_above(img, perms), perms)), [cardring(perms)], img)
    tap(button(els, "employees_edit_suspend"))
    els, img = look()
    dismiss, confirm = alert_pair(els)
    message = sorted(inside_alert(els, "StaticText"), key=lambda e: e["rect"]["y"])[-1]
    m = R(message)
    shot("suspend-read", alert_crop(els), [[m[0] - 8, m[1] - 6, m[2] + 16, m[3] + 12, 12]], img)
    shot("suspend-confirm", alert_crop(els), [pill(R(confirm))], img)
    tap(dismiss)

def account():
    open_tab(2)
    els, img = look()
    appearance = C(img, find(T("settings_theme_mode_system"), "StaticText", els)["rect"]["y"] - 30)
    shot("appearance-options", band(appearance), [cardring(appearance)], img)
    tap(bar_buttons(els)[-1])
    els, img = look()
    f = tf(els)
    n = C(img, R(f[0])[1] + 10)
    p = C(img, R(f[1])[1] + 10)
    shot("profile-fields", band(union(n, p)), [cardring(n), cardring(p)], img)
    bar_shot("profile-save", els, img)
    back()
    tap(find(T("settings_account_change_email_label"), "Button", prefix=True))
    els, img = look()
    field = C(img, R(tf(els)[0])[1] + 10)
    shot("change-email-field", band(field), [cardring(field)], img)
    bar_shot("change-email-send", els, img)
    back()
    tap(find(T("settings_account_passkey_label"), "Button", prefix=True))
    els, img = look()
    bar_shot("passkey-add", els, img)
    back()
    tap(find(T("settings_privacy_title"), "Button", prefix=True))
    els, img = look()
    switch = [e for e in els if e["type"] == "Switch" and e["rect"]["width"] == 63][0]
    crash = C(img, R(switch)[1] + 10)
    shot("privacy-crash-reports", band(union(header_above(img, crash), crash)), [pill(R(switch))], img)
    below = sorted([e for e in els if e["type"] == "Button" and e["rect"]["width"] == 370 and e["rect"]["y"] > R(switch)[1]], key=lambda e: e["rect"]["y"])
    docs = below[:1]
    for e in below[1:]:
        if e["rect"]["y"] - (R(docs[-1])[1] + R(docs[-1])[3]) < 3:
            docs.append(e)
    legal = union(*[R(d) for d in docs])
    shot("privacy-legal", band(union(header_above(img, legal), legal)), [cardring(legal)], img)
    back()
    tap(find(T("settings_export_title"), "Button", prefix=True))
    els, img = look()
    b = R(button(els, "settings_export_request"))
    shot("personal-export-request", band(b), [pill(b)], img)
    back()
    tap(find(T("settings_account_notifications_lable"), "Button", prefix=True))
    els, img = look()
    switches = sorted([e for e in els if e["type"] == "Switch" and e["rect"]["width"] == 370], key=lambda e: e["rect"]["y"])
    channels = C(img, R(switches[0])[1] + 10)
    shot("notifications-channels", band(union(header_above(img, channels), channels)), [cardring(channels)], img)
    mine = C(img, R(switches[2])[1] + 10)
    shot("notifications-mine", band(union(header_above(img, mine), mine)), [cardring(mine)], img)
    work_switch, els = reveal(lambda els: switch_below(els, "settings_notifications_business_header"), lo=200, hi=400)
    img = grab()
    work = C(img, R(work_switch)[1] + 10)
    shot("notifications-work", band(union(header_above(img, work), work)), [cardring(work)], img)
    back()
    delete, els = reveal_button("settings_account_delete_acc_label")
    tap(delete)
    els, img = look()
    switch = [e for e in els if e["type"] == "Switch" and e["rect"]["width"] == 63][0]
    texts = sorted([e for e in els if e["type"] == "StaticText" and e["rect"]["y"] > 170 and e["rect"]["height"] > 30], key=lambda e: e["rect"]["y"])
    top = R(texts[0])[1] - 10
    shot("delete-account-agree", [0, top, 402, R(switch)[1] + 28 + 14 - top], [pill(R(switch))], img)
    delete = [e for e in els if e["type"] == "Button" and e["rect"]["width"] == 370][-1]
    shot("delete-account-submit", band(R(delete)), [pill(R(delete))], img)
    back()

def settings_row(name, key):
    row, _ = reveal(lambda els: first(els, lambda e: e["type"] == "Button" and text_of(e).startswith(T(key))), 250, 550)
    row = R(row)
    shot(name, band(row, 58), [row + [13]], grab())

def settings_rows():
    open_tab(2)
    settings_row("settings-export", "settings_export_title")
    settings_row("settings-delete", "settings_account_delete_acc_label")
