from datetime import date, timedelta
from cap import *

def appointment_rows():
    return sorted([e for e in dump() if e["type"] == "Button" and e["rect"]["x"] == 16 and e["rect"]["width"] == 370 and 68 <= e["rect"]["height"] < 110 and e["rect"]["y"] > 180 and visible(e)], key=lambda e: e["rect"]["y"])

def near(day):
    following = day + timedelta(days=1)
    return following if following.month == day.month else day - timedelta(days=1)

def day_cell(els, day):
    return find(str(day.day), "StaticText", els, ymin=sheet_confirm(els)["rect"]["y"])

def calendar():
    home()
    els, img = look()
    d = days(els)
    shot("calendar-day", [0, 112, 402, 84], [R(d[3]) + [22]], img)
    shot("calendar-swipe", [0, 112, 402, 84], [[6, 126, 390, 60, 22]], img)
    shot("calendar-pick-date", [0, 54, 402, 62], [pill(R(bar_buttons(els)[-2]))], img)

def create():
    home()
    tap(bar_buttons()[-1])
    els, img = look()
    client = C(img, 176)
    shot("create-client", band(client), [cardring(client)], img)
    tap((200, 176))
    tap(find(" ".join(sample().clients[0])))
    tap(find(T("appointments_create_services_add"), "Button"))
    tap(find(sample().services[0].name))
    els, img = look()
    done = bar_buttons(els)[-1]
    next_group = find(sample().services[3].name, els=els)["rect"]["y"]
    shot("create-services", [0, 54, 402, next_group - 54 - 34], [pill(R(done))], img)
    tap(done)
    row = find(T("appointments_create_date"), "StaticText")["rect"]["y"] + 10
    tap((250, row))
    tap(day_cell(dump(), near(date.today())))
    tap(sheet_confirm())
    tap((250, row + 52))
    set_time(11, 0)
    tap(sheet_confirm())
    els, img = look()
    when = C(img, row)
    shot("create-date-time", band(when), [cardring(when)], img)
    note = C(img, row + 120)
    shot("create-note", band(note), [cardring(note)], img)
    bar_shot("create-submit", els, img)

def request_details(els, client):
    return first(els, lambda e: e["type"] == "Button" and text_of(e).startswith(" ".join(client)))

def request_action(els, details, key):
    middle = center(details)[1]
    return first(els, lambda e: e["type"] == "Button" and text_of(e) == T(key) and abs(center(e)[1] - middle) < 30)

def request_row(parts):
    top = R(parts[0])[1] - 12
    bottom = R(parts[-1])[1] + R(parts[-1])[3] + 12
    return [16, top, 370, bottom - top]

def request():
    home()
    tap(bar_buttons()[0])
    wait_for(lambda els: request_details(els, sample().booking_clients[0]), "the first request")
    els, img = look()
    client = request_details(els, sample().booking_clients[0])
    waiting = request_row([client])
    shot("request-card", band(waiting), [waiting + [19]], img)
    shot("requests-approve", band(waiting), [pill(R(request_action(els, client, "action_approve")))], img)
    shot("requests-decline", band(waiting), [pill(R(request_action(els, client, "action_decline")))], img)
    blocked = request_details(els, sample().booking_clients[1])
    taken = T("appointments_blocked_taken").split("%")[0]
    reason = first(els, lambda e: e["type"] == "Button" and text_of(e).startswith(taken))
    shot("requests-blocked", band(request_row([blocked, reason])), [pill(R(request_action(els, blocked, "appointments_request_change_time")))], img)
    tap(client)
    els, img = look()
    services = C(img, R(button(els, "appointments_create_services_add"))[1] - 20)
    shot("request-services", band(union(services, [16, services[1] - 36, 370, 36])), [cardring(services)], img)
    fields = tf(els)
    employee, when = C(img, R(fields[1])[1] + 10), C(img, R(fields[2])[1] + 10)
    shot("request-details", band(union(employee, when)), [cardring(employee), cardring(when)], img)
    tap(button(els, "quantity_increase"))
    els, img = look()
    approve = R(button(els, "appointments_request_save_and_approve"))
    shot("request-approve", band(approve), [pill(approve)], img)

def open_scheduled_today():
    for index in range(len(appointment_rows())):
        tap(appointment_rows()[index])
        complete = first(dump(), lambda e: e["type"] == "Button" and text_of(e) == T("appointments_details_complete"))
        if complete is not None:
            return complete
        back()
    raise LookupError("no appointment of today has started yet: run this section after 9:00")

def past():
    home()
    complete = open_scheduled_today()
    tap(find(T("appointments_details_no_show"), "Button"))
    els, img = look()
    dismiss, confirm = alert_pair(els)
    shot("no-show-confirm", alert_crop(els), [pill(R(confirm))], img)
    tap(dismiss)
    tap(complete)
    els, img = look()
    buttons = sorted([e for e in els if e["type"] == "Button" and e["rect"]["width"] == 370], key=lambda e: e["rect"]["y"])
    add, submit = buttons[0], buttons[-1]
    services = C(img, R(add)[1] + 20)
    shot("complete-services", band(union(services, [16, services[1] - 36, 370, 36])), [cardring(services)], img)
    price = C(img, R(tf(els)[0])[1] + 10)
    shot("complete-price", band(price), [cardring(price)], img)
    note = C(img, R(tf(els)[-1])[1] + 20)
    shot("complete-note", band(note), [cardring(note)], img)
    shot("complete-submit", band(R(submit)), [pill(R(submit))], img)

def open_upcoming():
    tomorrow = date.today() + timedelta(days=1)
    open_day(tomorrow)
    tap(wait_for(lambda els: appointment_rows(), "tomorrow's first appointment")[0])
    return tomorrow

def future():
    home()
    day = near(open_upcoming())
    tap(find(T("appointments_details_reschedule"), "Button"))
    tap(day_cell(dump(), day))
    els, img = look()
    label = day_cell(els, day)["rect"]
    cell = first(els, lambda e: e["type"] == "DateCell" and e["rect"]["x"] <= label["x"] < e["rect"]["x"] + 52 and e["rect"]["y"] <= label["y"] < e["rect"]["y"] + 52)
    month = first(els, lambda e: e["type"] == "CalendarMonth")
    time_row = first(els, lambda e: e["type"] == "TimeField")
    top = R(month)[1] - 8
    shot("reschedule-date", [8, top, 386, R(time_row)[1] - 6 - top], [R(cell) + [29]], img)
    c = R(sheet_confirm(els))
    top = c[1] - 12
    t = R(time_row)
    shot("reschedule-time", [8, top, 386, t[1] + t[3] + 14 - top], [pill([t[0] + t[2] - 72, t[1], 72, t[3]]), [c[0] - 4, c[1] - 4, c[2] + 8, c[3] + 8, 24]], img)
    tap([e for e in els if e["type"] == "Button" and e["rect"]["x"] < 40 and e["rect"]["width"] < 40 and e["rect"]["y"] > 300][0])
    tap(find(T("action_edit"), "Button"))
    els, img = look()
    services = C(img, R(button(els, "appointments_create_services_add"))[1] - 20)
    shot("edit-services", band(union(services, [16, services[1] - 36, 370, 36])), [cardring(services)], img)
    fields = tf(els)
    employee, when, note = C(img, R(fields[1])[1] + 10), C(img, R(fields[2])[1] + 10), C(img, R(fields[-1])[1] + 20)
    shot("edit-details", band(union(employee, note)), [cardring(employee), cardring(when), cardring(note)], img)
    bar_shot("edit-save", els, img)
    tap(button(els, "appointments_edit_cancel"))
    els, img = look()
    dismiss, confirm = alert_pair(els, "action_ignore")
    shot("cancel-reason", alert_crop(els), [alert_field_ring(els)], img)
    shot("cancel-confirm", alert_crop(els), [pill(R(confirm))], img)
    tap(dismiss)
