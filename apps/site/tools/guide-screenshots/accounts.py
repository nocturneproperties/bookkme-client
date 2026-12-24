import argparse, datetime, os, uuid
from collections import namedtuple
from concurrent.futures import ThreadPoolExecutor
from api import DebugUser, decode, email_of, text
from database import key, sql
from samples import SAMPLES

SCHEDULED, COMPLETED, CANCELLED, NO_SHOW = range(4)
BY_USER = 1
NOBODY = str(uuid.UUID(int=0))
OPENING_HOURS = [{1: "09:00", 2: "19:00"}]
Booking = namedtuple("Booking", "day time employee client service status")

APPOINTMENTS = [
    Booking(0, "09:00", 0, 0, 0, SCHEDULED), Booking(0, "10:30", 0, 1, 2, SCHEDULED), Booking(0, "13:30", 0, 3, 1, SCHEDULED),
    Booking(0, "14:30", 0, 4, 0, SCHEDULED), Booking(0, "16:00", 0, 6, 0, SCHEDULED), Booking(0, "11:30", 2, 1, 3, SCHEDULED),
    Booking(1, "10:00", 0, 2, 0, SCHEDULED), Booking(1, "13:00", 0, 5, 1, SCHEDULED), Booking(1, "15:00", 2, 7, 5, SCHEDULED),
    Booking(2, "09:30", 0, 7, 2, SCHEDULED), Booking(2, "13:00", 3, 8, 2, SCHEDULED), Booking(3, "11:00", 2, 0, 3, SCHEDULED),
    Booking(4, "10:30", 1, 2, 1, SCHEDULED), Booking(6, "12:00", 2, 9, 4, SCHEDULED),
    Booking(-1, "10:00", 0, 8, 0, COMPLETED), Booking(-1, "13:30", 0, 9, 1, NO_SHOW), Booking(-1, "16:00", 2, 3, 3, COMPLETED),
    Booking(-2, "11:00", 3, 1, 2, COMPLETED), Booking(-2, "15:00", 1, 4, 1, CANCELLED), Booking(-3, "12:00", 2, 5, 4, COMPLETED),
    Booking(-5, "10:30", 1, 8, 1, COMPLETED), Booking(-8, "14:00", 3, 6, 2, COMPLETED), Booking(-12, "11:00", 3, 0, 2, COMPLETED),
]
PROVIDERS = {True: (0, 1, 3), False: (0, 2)}
REQUESTS = [Booking(1, "11:30", 0, 0, 0, SCHEDULED), Booking(2, "15:00", 0, 1, 1, SCHEDULED), Booking(3, "10:00", 0, 2, 0, SCHEDULED)]


def prepare(language):
    sample = SAMPLES[language]
    owner = DebugUser(language, *sample.owner[:2])
    business = ensure_business(owner, sample.business, sample.currency)
    ensure_business(owner, sample.second_business, sample.currency)
    owner.call("PUT", f"/business/{business}/dashboard")
    ensure_opened(owner, business, sample)
    ensure_team(owner, business, sample)
    ensure_services(owner, business, sample)
    ensure_providers(owner, business, sample)
    ensure_clients(owner, business, sample)
    ensure_bookings(owner, business, sample)
    ensure_requests(owner, business, sample)
    move_bookings_to_today(owner, business, sample)
    DebugUser(language, *sample.newcomer)
    ensure_business(DebugUser(language, *sample.starter), sample.first_business, sample.currency)


def ensure_business(owner, name, currency):
    mine = [decode(business) for business in decode(owner.call("GET", "/business/mine")).get(2, [])]
    for business in mine:
        if text(business, 2) == name:
            return text(business, 1)
    created = decode(owner.call("POST", "/business", {1: name, 2: currency, 3: time_zone()}))
    return text(created, 1)


def ensure_opened(owner, business, sample):
    if any(decode(owner.call("GET", f"/business/{business}")).get(16, [])):
        return
    owner.call("PUT", f"/business/{business}", {1: business, 9: {1: [{1: day, 2: {1: OPENING_HOURS, 2: True}} for day in range(7)]}})
    owner.call("POST", f"/appointments/enabled/{business}")
    owner.call("PUT", f"/appointments/settings/{business}", {1: business, 2: False, 3: 0, 4: "", 5: False})
    owner.call("PUT", f"/business/{business}/link", {1: sample.link})


def ensure_team(owner, business, sample):
    known = {name_of(employee, 3) for employee in employees(owner, business)}
    for first_name, last_name, _ in sample.team:
        if f"{first_name} {last_name}" not in known:
            code = text(decode(owner.call("POST", f"/business/{business}/employee_invitation")), 4)
            DebugUser(owner.language, first_name, last_name).call("POST", "/business/employee_invitation/redeem", {1: code})
    labels = {f"{first} {last}": label for first, last, label in [sample.owner, *sample.team]}
    for employee in employees(owner, business):
        label = labels[name_of(employee, 3)]
        if 13 not in employee or text(employee, 13) != label:
            owner.call("PUT", f"/business/{business}/employee/{text(employee, 1)}", {
                1: employee[1], 2: employee[2], 3: employee[3], 4: employee[4], 5: employee.get(5), 6: employee.get(6),
                8: employee.get(8), 9: employee[9], 13: label, 15: employee.get(15),
            })


def ensure_services(owner, business, sample):
    known = {text(service, 4) for service in owner.items(f"/business/{business}/service")}
    groups = {text(group, 3): text(group, 1) for group in owner.items(f"/business/{business}/service_group")}
    for service in sample.services:
        if service.group not in groups:
            group = group_body(str(uuid.uuid4()), business, service.group)
            groups[service.group] = text(decode(owner.call("POST", f"/business/{business}/service_group", group)), 1)
        if service.name not in known:
            owner.call("POST", f"/business/{business}/service", {
                1: str(uuid.uuid4()), 2: business, 3: group_body(groups[service.group], business, service.group), 4: service.name,
                5: f"PT{service.minutes}M", 6: f"{sample.currency} {service.price}.00", 7: True, 8: utc_now(),
            })


def ensure_providers(owner, business, sample):
    team = {name_of(employee, 3): employee for employee in employees(owner, business)}
    members = [team[f"{first} {last}"] for first, last, _ in [sample.owner, *sample.team]]
    for service in owner.items(f"/business/{business}/service"):
        group = [offered.group for offered in sample.services if offered.name == text(service, 4)][0]
        providers = [text(members[position], 1) for position in PROVIDERS[group == sample.services[0].group]]
        current = [text(member, 1) for member in members if text(service, 1) in [text(decode(s), 1) for s in member.get(8, [])]]
        if sorted(current) != sorted(providers):
            owner.call("PUT", f"/business/{business}/service/{text(service, 1)}", {**{n: service[n] for n in range(1, 9) if n in service}, 9: {1: providers}})


def group_body(identifier, business, name):
    return {1: identifier, 2: business, 3: name, 4: utc_now()}


def ensure_clients(owner, business, sample):
    known = {name_of(client, 2) for client in clients(owner, business)}
    for first_name, last_name in sample.clients:
        if f"{first_name} {last_name}" not in known:
            owner.call("POST", f"/business/{business}/clients", {
                1: str(uuid.uuid4()), 2: first_name, 3: last_name, 5: email_of(first_name, last_name),
            })


def ensure_bookings(owner, business, sample):
    team, people, services = directory(owner, business, sample)
    drop_unplanned("appointment", business, [(team[b.employee], people[person(b, sample.clients)]) for b in APPOINTMENTS])
    booked = pairs("appointment", business)
    for position, booking in enumerate(APPOINTMENTS):
        employee, client, service = team[booking.employee], people[person(booking, sample.clients)], services[booking.service]
        if (hex_of(employee), hex_of(client)) not in booked:
            owner.call("POST", "/appointments/instant", {
                1: business, 2: employee, 3: {1: service, 2: 1}, 4: free_start(position), 5: "",
                6: quote(owner, business, service), 7: client,
            })


def ensure_requests(owner, business, sample):
    team, people, services = directory(owner, business, sample)
    drop_unplanned("appointment_request", business, [
        (team[r.employee], people.get(person(r, sample.booking_clients), NOBODY)) for r in REQUESTS
    ])
    requested = pairs("appointment_request", business)
    for position, request in enumerate(REQUESTS):
        known_client = people.get(person(request, sample.booking_clients), NOBODY)
        if (hex_of(team[request.employee]), hex_of(known_client)) in requested:
            continue
        client = DebugUser(owner.language, *sample.booking_clients[request.client])
        client.call("POST", "/appointments/request", {
            1: business, 2: team[request.employee], 3: {1: services[request.service], 2: 1},
            4: free_start(len(APPOINTMENTS) + position), 5: "", 6: quote(client, business, services[request.service]),
        })


def move_bookings_to_today(owner, business, sample):
    team, people, _ = directory(owner, business, sample)
    statements = []
    for booking in APPOINTMENTS:
        completed_by = BY_USER if booking.status == COMPLETED else "NULL"
        statements.append(
            f"UPDATE appointment SET {period(booking, sample)}, status = {booking.status}, completed_by = {completed_by} "
            f"WHERE {of(business, team[booking.employee], people[person(booking, sample.clients)])};"
        )
    for request in REQUESTS:
        statements.append(
            f"UPDATE appointment_request SET {period(request, sample)}, status = 0, expired = 0, resolved_at = NULL "
            f"WHERE {of(business, team[request.employee], people[person(request, sample.booking_clients)])};"
        )
    sql("START TRANSACTION;" + "".join(statements) + "COMMIT;")


def drop_unplanned(table, business, planned):
    kept = ", ".join(f"({key(employee)}, {key(client)})" for employee, client in planned)
    sql(f"DELETE FROM {table} WHERE business_id = {key(business)} AND (employee_id, client_id) NOT IN ({kept});")


def of(business, employee, client):
    return f"business_id = {key(business)} AND employee_id = {key(employee)} AND client_id = {key(client)}"


def person(booking, people):
    return " ".join(people[booking.client])


def period(booking, sample):
    hour, minute = map(int, booking.time.split(":"))
    day = datetime.date.today() + datetime.timedelta(days=booking.day)
    start = datetime.datetime.combine(day, datetime.time(hour, minute)).astimezone(datetime.timezone.utc)
    end = start + datetime.timedelta(minutes=sample.services[booking.service].minutes)
    return f"date_start = '{start:%Y-%m-%d %H:%M:%S}', date_end = '{end:%Y-%m-%d %H:%M:%S}'"


def pairs(table, business):
    return {tuple(row) for row in sql(f"SELECT HEX(employee_id), HEX(client_id) FROM {table} WHERE business_id = {key(business)};")}


def directory(owner, business, sample):
    team = {name_of(employee, 3): text(employee, 1) for employee in employees(owner, business)}
    people = {name_of(client, 2): text(client, 1) for client in clients(owner, business)}
    services = {text(service, 4): text(service, 1) for service in owner.items(f"/business/{business}/service")}
    return (
        [team[f"{first} {last}"] for first, last, _ in [sample.owner, *sample.team]],
        people,
        [services[service.name] for service in sample.services],
    )


def quote(user, business, service):
    return text(decode(user.call("POST", f"/business/{business}/service/quote", {1: [service]})), 3)


def free_start(position):
    day = datetime.date.today() + datetime.timedelta(days=30 + position)
    return datetime.datetime.combine(day, datetime.time(12, 0)).astimezone(datetime.timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")


def employees(owner, business):
    return owner.items(f"/business/{business}/employee")


def clients(owner, business):
    return [decode(client) for client in decode(owner.call("GET", f"/business/{business}/clients?limit=50")).get(1, [])]


def name_of(person, first_field):
    return f"{text(person, first_field)} {text(person, first_field + 1)}".strip()


def hex_of(identifier):
    return identifier.replace("-", "").upper()


def utc_now():
    return datetime.datetime.now(datetime.timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")


def time_zone():
    return "/".join(os.path.realpath("/etc/localtime").split("/")[-2:])


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="Create the screenshot accounts in the dev backend and move their bookings to today")
    parser.add_argument("languages", nargs="*", help="en, uk or pl; all three when left out")
    chosen = parser.parse_args().languages or list(SAMPLES)
    with ThreadPoolExecutor(len(chosen)) as pool:
        list(pool.map(prepare, chosen))
    for language in chosen:
        print(f"{language}: {SAMPLES[language].business}, signed in as {' '.join(SAMPLES[language].owner[:2])}")
