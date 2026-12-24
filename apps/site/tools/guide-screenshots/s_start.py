from cap import *

def sign_in():
    open_signed_out()
    els, img = look()
    passkey, create = R(button(els, "sign_in_passkey_button")), R(button(els, "sign_in_sign_up_button"))
    crop = [0, passkey[1] - 23, 402, create[1] + create[3] + 12 - passkey[1] + 23]
    shot("sign-in-passkey", crop, [pill(passkey)], img)
    shot("sign-in-create", crop, [pill([create[0] - 4, create[1] - 4, create[2] + 8, create[3] + 8])], img)

def first_steps():
    switch_account(sample().newcomer)
    steps_shot("get-started")
    switch_account(sample().starter)
    steps_shot("set-up-booking")

def steps_shot(name):
    els, img = look()
    heading = first(els, lambda e: e["type"] == "StaticText" and e["rect"]["y"] > 60)
    cards = [e for e in els if e["type"] == "Button" and e["rect"]["x"] == 16 and 200 < e["rect"]["y"] < 780]
    bottom = max(e["rect"]["y"] + e["rect"]["height"] for e in cards)
    top = heading["rect"]["y"] - 16
    shot(name, [0, top, 402, bottom + 12 - top], [], img)

def demo():
    open_signed_out()
    start_demo()
    follow_system_theme()
    tap(tab_button(2))
    keep = R(first(dump(), lambda e: e["type"] == "Button" and text_of(e).startswith(T("settings_demo_keep"))))
    shot("settings-keep-demo", [0, keep[1] - 46, 402, 185], [keep + [16]], grab())
