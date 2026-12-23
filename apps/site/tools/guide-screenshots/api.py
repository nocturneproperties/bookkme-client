import datetime, os, struct, urllib.error, urllib.request, uuid

API = os.environ.get("API_URL", "http://localhost/api")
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
            if isinstance(item, float):
                out += varint(number << 3 | 1) + struct.pack("<d", item)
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
    try:
        return urllib.request.urlopen(request, timeout=20).read()
    except urllib.error.HTTPError as error:
        if error.code == 401:
            raise Unauthorized(f"{method} {path}: 401") from error
        raise RuntimeError(f"{method} {path}: {error.code} {error.read()!r}") from error


def accepted_documents():
    now = datetime.datetime.now(datetime.timezone.utc).isoformat()
    versions = {}
    for document in sorted(decode_list(send("GET", "/user/legal")), key=lambda d: text(d, 4)):
        if text(document, 4) <= now:
            versions[document.get(1, [PRIVACY_POLICY])[0]] = text(document, 2)
    return {kind + 1: versions.get(kind) for kind in (PRIVACY_POLICY, TERMS_OF_SERVICE, DATA_PROCESSING_AGREEMENT)}


class DebugUser:
    def __init__(self, language, first_name, last_name):
        self.language, self.first_name, self.last_name = language, first_name, last_name
        self.email = email_of(first_name, last_name)
        tokens = decode(send("POST", "/debug/sign_in", {
            1: self.email,
            2: {1: str(uuid.uuid5(uuid.NAMESPACE_DNS, self.email)), 2: "Screenshots"},
            3: first_name,
            4: last_name,
            5: accepted_documents(),
        }, language=language))
        self.token = text(tokens, 1)

    def call(self, method, path, body=None):
        return send(method, path, body, self.token, self.language)

    def items(self, path):
        return decode_list(self.call("GET", path))


LATIN = dict(zip(
    "абвгґдеєжзиіїйклмнопрстуфхцчшщьюяąćęłńóśźż",
    "a b v h g d e ie zh z y i i i k l m n o p r s t u f kh ts ch sh shch _ iu ia a c e l n o s z z".replace("_", "-").split(),
))


def email_of(first_name, last_name):
    name = f"{first_name}.{last_name}".lower()
    return "".join(LATIN.get(letter, letter) for letter in name).replace("-", "").replace("'", "").replace("ʼ", "") + "@example.com"
