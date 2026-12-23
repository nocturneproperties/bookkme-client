# Guide screenshots

Scripts that capture the close-ups the site's guides show beside their steps (see **Guides** → **Screenshots** in `apps/site/README.md`). They write the 2× WebP crops, with the tap ring baked in, straight into `apps/site/src/jsMain/resources/public/screenshots/<business|clients|landing>/<en|uk|pl>/<light|dark>/<name>.webp`, so a run reproduces every variant a guide needs.

- **Business** crops come from the iOS app (dev build) in the simulator, signed in as the owner of the demo business. The scripts tap through the app with `mobilecli`, find controls by their accessibility labels and by the moko strings of the current language, and crop the simulator's screenshots.
- **Landing** screens are full screens of the same iOS app for **Everything your business runs on** on `/`, taken on a demo business whose data is in the page's language (see **Landing screens**).
- **Client** crops come from the booking demo on the local site's `/clients` page, driven in headless Chrome over the DevTools protocol.

## When to run them

Recapture in the same change whenever a feature changes something a guide's close-up shows: a label, a control's position, a new row or switch on a captured screen, a reworded string in any language, or a colour. Run the section that covers the screen (see the table below) in all three languages (each run saves light and dark), look at the result with `sheet.py`, and commit the changed `.webp` files with the feature. A new step gets a new name in a section function and in the guide (`GuideScreen.Screenshot("<name>")`). `./gradlew :site:jsNodeTest` (`GuideScreenshotsTest`) fails when a named screenshot is missing in any variant or a file is no guide's.

## Setup

1. **Simulator**: boot an iPhone 17 simulator (402×874 pt; the crops and the y ranges in the scripts assume it) and install the dev app (`me.bookk.ios.dev`), built against the local backend (`https://local-app.bookkme.app/api`). With more than one iPhone 17 booted the scripts stop; name yours with `SIMULATOR=<udid>`.
2. **Demo business**: sign in as Olivia Bennett, owner of **Lumen Studio**, the demo business with fictional employees (Noah Fischer, Chloe Martin), clients and services (Hair, Nails groups). Never capture real people's data. The appointment sections need:
   - a scheduled appointment today (`past` opens today's appointments until one offers Complete),
   - a waiting booking request (`request` opens the first one; a new demo business has some),
   - an upcoming appointment later this week, after today (`future` opens the first one that offers Reschedule),
   - a client called Emma Collins and the services Women's haircut and Manicure,
   - the Contacts permission granted once, with the simulator's sample contacts (Anna Haro, Hank Zakroff, …) for the import picker.
3. **Tools**:
   - `npm i -g mobilecli` (or point `MOBILECLI` at the binary),
   - a Python with Pillow: `python3 -m venv ~/.venvs/guide-shots && ~/.venvs/guide-shots/bin/pip install pillow`, then `export PYTHON=~/.venvs/guide-shots/bin/python`,
   - Xcode's command line tools, which build the capture library (below),
   - for client crops: Node 22+ and Google Chrome.

## Business crops

```sh
cd apps/site/tools/guide-screenshots
$PYTHON run.py                                            # every section, all three languages
$PYTHON run.py --lang uk                                  # one language
$PYTHON run.py --lang en,pl s_biz.services s_biz.team     # some sections
```

One walk through a screen saves its light and dark crops together. The run first sets the app's theme (Settings → Appearance) to System, which the capture library needs. Each section launches the app with `-AppleLanguages (<lang>) -AppleLocale <en_GB|uk_UA|pl_PL>` (en_GB for the 24-hour clock), checks that the dashboard is in that language, walks to its screen and saves its crops. A failing section prints its traceback and `FAILED`, the rest go on, and the run exits with an error that lists the failed sections. The sections never save, confirm or delete anything: every dialog is closed with its Cancel or Ignore button.

### The capture library

`capture_hooks.m` is built into `apps/site/build/guide-screenshots/` and injected into the app at launch (`DYLD_INSERT_LIBRARIES`, simulator only; the app itself is not changed). It turns UIKit animations off, speeds up the remaining ones, and switches the app between light and dark on a Darwin notification, so the theme changes in place with a dialog or a menu still open.

Most of a run is spent reading the accessibility tree: a `mobilecli` dump takes 3–5 s, a screenshot about 1.4 s, a tap about 0.5 s. `dump()` therefore keeps its result until the next tap or scroll. Other heavy work on the machine (a second simulator, an emulator, a Gradle build) slows a run down a lot.

| Section | Screens | Crops |
|---|---|---|
| `s_appt.calendar` | Dashboard week strip, date picker | `calendar-*` |
| `s_appt.create` | Create appointment | `create-*` |
| `s_appt.request` | The first waiting request and its Request screen; nothing is saved | `request-*` |
| `s_appt.past` | Today's first scheduled appointment: no-show, complete | `no-show-confirm`, `complete-*` |
| `s_appt.future` | An upcoming appointment this week: reschedule, edit, cancel | `reschedule-*`, `edit-*`, `cancel-*` |
| `s_biz.history` | Appointment history, filters | `history-*` |
| `s_biz.rules` | Appointment settings | `rules-*` |
| `s_biz.settings_screen` | Business settings, work hours | `business-*`, `work-hours-*` |
| `s_biz.link` | Booking link | `link-*` |
| `s_biz.export` | Business data export | `business-export-request` |
| `s_biz.menu` | Business switcher: create, join | `create-business-*`, `join-business-*` |
| `s_biz.clients` | Add, edit, delete client, import | `client-*`, `import-*` |
| `s_biz.services` | Add, edit service | `service-*` |
| `s_biz.team` | Invite, employee, suspend | `invite-generate`, `employee-*`, `suspend-*` |
| `s_biz.account` | Settings tab: appearance, profile, email, passkey, privacy, export, notifications, delete account | `appearance-options`, `profile-*`, `change-email-*`, `passkey-add`, `privacy-*`, `personal-export-request`, `notifications-*`, `delete-account-*` |
| `s_biz.settings_rows` | Settings tab: the rows beside Log out | `settings-export`, `settings-delete` |
| `s_biz.demo` | Settings tab of a demo account: Keep this account. Not in the default run: install the app fresh, start a demo from the sign-in screen, then run it by name | `settings-keep-demo` |

The first set of crops predates these scripts and has no section yet: the tab bar (`tab-*`), the rows and bar buttons that lead to a screen (`appointments-*`, `appointment-*`, `business-clients`/`-data-export`/`-employees`/`-link`/`-menu-*`/`-services`/`-settings`, `clients-*`, `client-edit`, `employees-*`, `employee-suspend`, `services-*`, the other `settings-*`, `edit-appointment-cancel`, `edit-client-delete`), the signed-out and set-up screens (`sign-in-*`, `get-started`, `set-up-booking`) and the client's `booking-services`. When one of them changes, add it to the section that already opens its screen, then run that section.

### Writing a section

A section is a function in `s_appt.py` or `s_biz.py` (`from cap import *`). The building blocks:

- `drv.py`: `dump()` (the accessibility tree with rects in points, cached until the next interaction; `fresh=True` reads again), `find(text, type)`, `tap(element_or_point)`, `drag(...)` (a slow drag that does not fling), `reveal(pick)` (scrolls until the picked element sits in a y range), `strings(lang)` (every moko string of that language).
- `cap.py`:
  - finding controls: `T(key)` (a moko string in the current language), `button(els, key)`, `reveal_button(key)`, `field_below(els, header_key)`, `switch_below(els, header_key)`, `bar_buttons()` (the navigation bar's buttons, left to right),
  - `look()` returns the tree and a light and dark screenshot of the same moment, and takes them again if the screen changed meanwhile,
  - shapes: `C(img, y)` (the card around y, found from the pixels, since SwiftUI cards have no element of their own), `band(rect)` (a full-width crop around a rect), `union(...)`, and the rings `pill(rect)`, `cardring(rect)` and `rowring(field)`,
  - `shot(name, crop, rings, img)` saves the crop in both themes and fails when the light one is not light or the dark one is not dark; `bar_shot(name, els, img)` is the same for a button in the navigation bar,
  - alerts: `alert_pair(els)` returns the dismissing button (found by its Cancel or Ignore label) and the confirming one, and fails when it cannot tell them apart.
- `crop.py`: `save(...)` crops at the simulator's 3× scale, draws the rings (#0A84FF, 2.5 pt wide, 3 pt outside the control, the radius of the control's shape + 3) and writes the 2× WebP at quality 88.

Crop to what the step is about: the card or control and its section header, full width (402 pt), nothing of other steps. Leave out anything that shows the environment (the dev host in the booking link, system status bar). Ring the control the step tells the user to tap or fill; for a whole card ring the card.

## Landing screens

`landing_demo.py` prepares the business and `s_landing.features` captures its six screens (`appointments`, `requests`, `clients`, `services`, `team`, `businesses`) in light and dark, 402×874 pt without rings:

```sh
export SIMULATOR=<udid>                                   # an iPhone 17 simulator of its own
$PYTHON landing_demo.py uk "<path>/BookkMe Dev.app"
$PYTHON run.py --lang uk s_landing.features                # or s_landing.team for the team screen alone
```

`landing_demo.py` **uninstalls the dev app from the simulator first**, so run it on a simulator you use for nothing else. It then:

- starts a demo in the app in that language (the server's sample data, prices and currency follow it),
- signs six colleagues in through the API (`demo_api.py`, protobuf) and lets them join with invite codes from the app,
- gives the first one edit rights in the app, and through them names the business, the team and the clients and adds services from `SAMPLES`,
- joins the colleague's own demo business, so the switcher lists two.

It needs the local backend. A language takes seven demo accounts and the server allows about one a minute, so the script waits between them (about 10 minutes per language). The bookings are for the day the demo was started: capture on the same day. The simulator's status bar is set to 9:41 with full battery.

## Client crops

```sh
cd apps/site && ../../gradlew kobwebStart            # the site on http://localhost:8080 (or set SITE_URL)
"/Applications/Google Chrome.app/Contents/MacOS/Google Chrome" --headless=new --remote-debugging-port=9333 \
  --user-data-dir=/tmp/guide-shots-chrome --no-first-run --hide-scrollbars about:blank &
apps/site/tools/guide-screenshots/clients.sh                     # all six variants
```

`web/client.mjs` opens `/clients` (`/uk/clients`, `/pl/clients`) in each colour scheme at 1440×1100 and 3× scale, walks the booking demo (add a service, Continue, specialist, a time slot, review) and saves the raw screenshots with the rects of the controls it needs; `client_crop.py` crops them (`booking-continue`, `booking-specialist`, `booking-time`, `booking-review`, `booking-send`). It picks a day after today, so the free times do not depend on the hour of the run; the dates themselves move with the day, so recapture all six variants together. Close leftover tabs (`curl localhost:9333/json`) if pages stay blank.

## Checking the result

```sh
$PYTHON apps/site/tools/guide-screenshots/sheet.py business uk dark /tmp/sheet.png client-name client-contacts …
$PYTHON apps/site/tools/guide-screenshots/missing.py   # steps that still have no screen
./gradlew :site:jsNodeTest
```

`sheet.py` stacks crops of one variant into one image to look at. Check the Ukrainian and Polish variants in particular: their longer labels wrap and push controls down.

## What stays text-only

A step without a capture stays a text-only card (never a picture of another step). These cannot be captured with the scripts:

- system prompts: passkey and Face ID, notification and Contacts permission,
- waiting states and results that need the backend to finish work (an export being prepared, Download export, the import summary),
- things that happen outside the app: sending a code to a colleague, the email code, the Telegram bot,
- signed-out screens (create account, sign in) and the first-business and set-up checklists, which need a fresh account,
- answering a booking request (Approve and Decline in the list), which would use the request up,
- the client Mini App's signed-in screens (bookings, settings, export, delete account, legal), which run only inside Telegram; their guides keep the `ClientAppScreens` sketches.

## Gotchas

- `mobilecli dump ui` without `--full` leaves out some elements (filter chips).
- `io swipe` flings to the end of a list; use `drag` (900 ms) or `reveal` to scroll in steps. Drag coordinates must be integers.
- The system appearance does not reach the running app; the capture library sets the theme instead.
- An `ActivityIndicator` stays in the tree for every button that can load, so its presence says nothing about loading.
- `find` only matches elements on screen (x 0…402): paged views (the week strip) keep off-screen copies of their cells.
- Write every section for all three languages: find controls by `T(key)` or by the section header above them (`field_below(els, key)`), never by x positions or widths, which move with longer Ukrainian and Polish labels. `set_time(hour, minute)` turns the wheels of an open time picker.
- Alerts put their buttons side by side in English and stacked in Ukrainian, so a position says nothing about what a button does. Always close an alert with the first button of `alert_pair(els)`. A no-show confirmed by mistake can only be taken back by changing the appointment's date, time or employee in Edit.
- `from cap import *` copies `LANG` once at import: a section reads the language through `relaunch()` and `T()`, never directly.
- `shot` trims a sliver of the line above (a footnote's descenders) off a full-width crop's top edge.
