import datetime, os, time, urllib.error, urllib.request, uuid

API = os.environ.get("API_URL", "http://localhost/api")
BEAUTY = 1
PRIVACY_POLICY, TERMS_OF_SERVICE, DATA_PROCESSING_AGREEMENT = 0, 1, 2


def varint(value):
    out = bytearray()
    while value > 127:
        out.append(value & 127 | 128)
        value >>= 7
    out.append(value)
    return bytes(out)


def encode(fields):
    out = b""
    for number, value in fields.items():
        for item in value if isinstance(value, list) else [value]:
            if item is None:
                continue
            if isinstance(item, int):
                out += varint(number << 3) + varint(int(item))
                continue
            data = item.encode() if isinstance(item, str) else encode(item) if isinstance(item, dict) else item
            out += varint(number << 3 | 2) + varint(len(data)) + data
    return out


def read_varint(data, at):
    value = shift = 0
    while True:
        byte = data[at]
        at += 1
        value |= (byte & 127) << shift
        shift += 7
        if byte < 128:
            return value, at


def decode(data):
    fields, at = {}, 0
    while at < len(data):
        key, at = read_varint(data, at)
        kind = key & 7
        if kind == 0:
            value, at = read_varint(data, at)
        elif kind in (1, 5):
            size = 8 if kind == 1 else 4
            value, at = data[at:at + size], at + size
        else:
            size, at = read_varint(data, at)
            value, at = data[at:at + size], at + size
        fields.setdefault(key >> 3, []).append(value)
    return fields


def decode_list(data):
    count, at = read_varint(data, 0)
    items = []
    for _ in range(count):
        size, at = read_varint(data, at)
        items.append(decode(data[at:at + size]))
        at += size
    return items


def text(message, number):
    return message[number][0].decode()


class Unauthorized(RuntimeError):
    pass


def send(method, path, body=None, token=None, language="en"):
    headers = {"Content-Type": "application/protobuf", "Accept": "application/protobuf", "Accept-Language": language}
    if token:
        headers["Authorization"] = f"Bearer {token}"
    data = None if body is None else encode(body)
    request = urllib.request.Request(f"{API}{path}", data=data, method=method, headers=headers)
    for _ in range(8):
        try:
            return urllib.request.urlopen(request, timeout=20).read()
        except urllib.error.HTTPError as error:
            if error.code == 401:
                raise Unauthorized(f"{method} {path}: 401") from error
            if error.code not in (429, 503) or path != "/auth/demo":
                raise RuntimeError(f"{method} {path}: {error.code} {error.read()!r}") from error
            time.sleep(20)
    raise RuntimeError(f"{method} {path}: still limited")


def accepted_documents():
    now = datetime.datetime.now(datetime.timezone.utc).isoformat()
    versions = {}
    for document in sorted(decode_list(send("GET", "/user/legal")), key=lambda d: text(d, 4)):
        if text(document, 4) <= now:
            versions[document.get(1, [PRIVACY_POLICY])[0]] = text(document, 2)
    return {kind + 1: versions.get(kind) for kind in (PRIVACY_POLICY, TERMS_OF_SERVICE, DATA_PROCESSING_AGREEMENT)}


class DemoUser:
    def __init__(self, language, first_name, last_name):
        self.language = language
        started = send("POST", "/auth/demo", {
            1: {1: str(uuid.uuid4()), 2: "Screenshots"},
            2: accepted_documents(),
            3: "Europe/Warsaw",
            4: BEAUTY,
        }, language=language)
        self.sign_in(started)
        self.call("PATCH", "/user/me", {2: first_name, 3: last_name})

    def sign_in(self, tokens):
        tokens = decode(tokens)
        self.token, self.refresh_token = text(tokens, 1), text(tokens, 2)

    def call(self, method, path, body=None):
        try:
            return send(method, path, body, self.token, self.language)
        except Unauthorized:
            self.sign_in(send("POST", "/auth/refresh", token=self.refresh_token))
            return send(method, path, body, self.token, self.language)

    def join(self, code):
        self.call("POST", "/business/employee_invitation/redeem", {1: code})

    def invite(self, business):
        return text(decode(self.call("POST", f"/business/{business}/employee_invitation")), 4)

    def rename_business(self, business, name):
        self.call("PUT", f"/business/{business}", {1: business, 2: name})

    def employees(self, business):
        return decode_list(self.call("GET", f"/business/{business}/employee"))

    def clients(self, business):
        return [decode(client) for client in decode(self.call("GET", f"/business/{business}/clients?limit=50"))[1]]

    def services(self, business):
        return decode_list(self.call("GET", f"/business/{business}/service"))
