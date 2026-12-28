# Guide screenshots

Scripts that capture the close-ups the site's guides show beside their steps (see **Guides** → **Screenshots** in `apps/site/README.md`). They write the 2× WebP crops, with the tap ring baked in, straight into `apps/site/src/jsMain/resources/public/screenshots/<business|clients|landing>/<en|uk|pl>/<light|dark>/<name>.webp`, so a run reproduces every variant a guide needs.

- **Business** crops come from the iOS app (dev build) in a simulator of its own, signed in to an account prepared in the dev database for that language. A small library loaded into the app taps, reads the screen and takes the screenshots, so nothing goes through `mobilecli` or a mobile MCP.
- **Landing** screens are full screens of the same app and account for **Everything your business runs on** on `/`.
- **Client** crops come from the booking demo on the local site's `/clients` page, driven in headless Chrome over the DevTools protocol.

## When to run them

Recapture in the same change whenever a feature changes something a guide's close-up shows: a label, a control's position, a new row or switch on a captured screen, a reworded string in any language, or a colour. Run the section that covers the screen (see the table below) in all three languages (each run saves light and dark), look at the result with `sheet.py`, and commit the changed `.webp` files with the feature. A new step gets a new name in a section function and in the guide (`GuideScreen.Screenshot("<name>")`). `./gradlew :site:jsNodeTest` (`GuideScreenshotsTest`) fails when a named screenshot is missing in any variant or a file is no guide's.

## Setup

1. **Backend**: the local dev backend with its debug service, whose `POST /api/debug/sign_in` signs in without a passkey and creates the account if there is none. `accounts.py` calls it on `http://localhost/api`; the app uses `https://local-app.bookkme.app/api`. The database container is `dev-database-1` (another name: `DEV_DATABASE=<name>`).
2. **App**: a simulator build of the `dev` scheme, passed once with `--app`; it stays installed until you pass a newer build. It must be a Debug build, the only one that can sign in without a passkey:
   ```sh
   cd apps/iosApp && xcodebuild -project iosApp.xcodeproj -scheme dev -configuration Debug -destination 'generic/platform=iOS Simulator' \
     -derivedDataPath <folder> build CODE_SIGN_IDENTITY=- CODE_SIGN_STYLE=Manual ARCHS=arm64 ONLY_ACTIVE_ARCH=YES
   ```
3. **Simulator**: nothing to do. `run.py` creates and boots **BookkMe Guides**, an iPhone 17 (402×874 pt, which the scripts assume), grants it Contacts and sets its status bar to 9:41. Don't use it for anything else: a run signs its app out and replaces its contacts. Other simulators are never touched. It takes about 3 GB of disk space.
4. **Tools**: Xcode's command line tools, Docker, and a Python with Pillow: `python3 -m venv ~/.venvs/guide-shots && ~/.venvs/guide-shots/bin/pip install pillow`, then `export PYTHON=~/.venvs/guide-shots/bin/python`. For client crops: Node 22+ and Google Chrome.

## Business crops and landing screens

```sh
cd apps/site/tools/guide-screenshots
$PYTHON run.py --app "<path>/BookkMe Dev.app"             # install this build, then every section in all three languages
$PYTHON run.py --lang uk                                  # one language
$PYTHON run.py --lang en,pl s_biz.services s_biz.team     # some sections
```

A full run takes about three and a half minutes per language. For each language it prepares the account, signs in and walks through the sections without restarting the app; only the `s_start` sections sign in to other accounts. Each section starts with `home()`, prints its time, and saves the light and dark crops together. Sections always run in the order of the table below, whatever order you name them in: `s_start` comes last because it leaves the app in another account. After a failed section the app signs in to the owner again, the rest go on, and the run ends with an error that lists the failed ones. Run after 9:00: `s_appt.past` and `s_places.appointment_details` need an appointment of today that has started.

The sections never save, confirm or delete anything: every dialog is closed with its Cancel or Ignore button.

### Accounts

`samples.py` holds what each language's screenshots show: the business, the owner, six colleagues, clients, services with prices, and contacts. Names are fictional, usual for the language and not clichés; the currency is EUR for English, UAH for Ukrainian and PLN for Polish. Never use real people's data.

`accounts.py` puts it into the dev database. `run.py` calls it before every language and it can run alone (`python3 accounts.py uk`). It creates only what is missing, so the first run takes a few seconds and later ones about one:

- the owner's business with hours, link, team, services, clients, appointments for the past and coming days, and three waiting requests, the second at a time an appointment already takes,
- a second business for the switcher,
- `newcomer`, an account without a business (**Get started**), and `starter`, one with an empty business (**Set up online booking**).

The backend refuses bookings in the past, so appointments are booked through the API for free times a month ahead and then moved around today with SQL (`database.py`). The same step puts back the statuses, so every run starts from the same day. Accounts get the email `<first>.<last>@example.com`.

A section that needs new data gets it in `samples.py` and `accounts.py`, never by tapping it together in the app.

### The capture library

`capture_agent.m` is built into `apps/site/build/guide-screenshots/` when it changes and loaded into the app at launch (`DYLD_INSERT_LIBRARIES`, simulator only). It listens on a local port for one JSON command per line:

| Command | What it does |
|---|---|
| `tree` | the elements on screen, only the frontmost layer when a sheet or alert is open |
| `tap`, `drag` | touches |
| `scroll`, `top` | moves the scroll view directly, without a fling |
| `time` | sets the open time picker |
| `settle` | waits until no request to the backend is running and the picture has stopped changing |
| `screen` | the rendered screen |
| `theme` | light or dark in place, with a dialog or menu still open |
| `contacts` | replaces the simulator's contacts |

It also turns animations off, keeps the keyboard closed (it loads slowly and nothing is typed).

Signing in is the app's own: a Debug build that finds `BOOKKME_CAPTURE_EMAIL` in its environment at launch signs in to that account through `POST /api/debug/sign_in` (`:feature:authorization:debug`, see [Sign in without a passkey](../../../../docs/operations/authorization/sign-in-without-passkey.md)). `drv.launch` sets it when a section names an account; without it the app opens signed out (`s_start.sign_in`, `s_start.demo`).

### Sections

| Section | Screens | Crops |
|---|---|---|
| `s_appt.calendar` | Dashboard week strip, date picker | `calendar-*` |
| `s_appt.create` | Create appointment | `create-*` |
| `s_appt.request` | Requests: the first waiting request, the one whose time is taken; the Request screen | `requests-*`, `request-*` |
| `s_appt.past` | Today's first started appointment: no-show, complete | `no-show-confirm`, `complete-*` |
| `s_appt.future` | Tomorrow's first appointment: reschedule, edit, cancel | `reschedule-*`, `edit-*`, `cancel-*` |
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
| `s_places.dashboard` | Dashboard: bar buttons, first appointment, tab | `appointments-bar`/`-new`/`-requests`/`-row`, `tab-dashboard` |
| `s_places.appointment_details` | Appointment: bar and action buttons | `appointment-*`, `edit-appointment-cancel` |
| `s_places.business_rows` | Business tab: rows, switcher menu, tab | `business-<row>`, `business-menu-*`, `appointments-history`, `appointments-settings`, `tab-business` |
| `s_places.lists` | Client, service and employee lists | `clients-*`, `client-edit`, `client-suspend`, `edit-client-delete`, `services-*`, `employees-*`, `employee-suspend` |
| `s_places.settings` | Settings tab: rows, tab | the other `settings-*`, `tab-settings` |
| `s_landing.features` | The landing page's six screens, full size without rings | `landing/*` |
| `s_start.sign_in` | Sign-in screen | `sign-in-*` |
| `s_start.first_steps` | Get started, Set up online booking | `get-started`, `set-up-booking` |
| `s_start.demo` | Settings tab of a demo account; the server allows about one demo a minute | `settings-keep-demo` |

The client's `booking-services` has no section yet.

### Writing a section

A section is a function in one of the `s_*.py` files (`from cap import *`), listed in `SECTIONS` in `run.py`. The building blocks:

- `drv.py`: `dump()` (the elements with rects in points, cached until the next interaction; `fresh=True` reads again), `find(text, type)`, `tap(element_or_point)`, `scroll(distance)`, `reveal(pick)` (scrolls until the picked element sits in a y range), `set_time(hour, minute)`, `wait_for(pick, what)`, `strings(lang)` (every moko string of that language). Every interaction settles by itself, so a section has no sleeps.
- `cap.py`:
  - getting around: `home()` (closes what is open and goes back to today on the Dashboard), `open_tab(index)`, `open_day(date)`, `sample()` (the language's data),
  - finding controls: `T(key)` (a moko string in the current language), `button(els, key)`, `reveal_button(key)`, `field_below(els, header_key)`, `field_beside(els, label_key)`, `switch_below(els, header_key)`, `row_of(els, label_key)` (the rect of the list row with that label, for one setting of a grouped card), `bar_buttons()` (the navigation bar's buttons, left to right),
  - `look()` returns the elements and a light and dark screenshot of the same moment,
  - shapes: `C(img, y)` (the card around y, found from the pixels, since SwiftUI cards have no element of their own), `band(rect)` (a full-width crop around a rect), `union(...)`, `with_header(rect)` (the rect with the section header above it), and the rings `pill(rect)`, `cardring(rect)`, `rowring(field)` and `inside_ring(row)` (a whole row of a grouped card, its hint included),
  - `shot(name, crop, rings, img)` saves the crop in both themes and fails when the light one is not light or the dark one is not dark; `bar_shot(name, els, img)` is the same for a button in the navigation bar,
  - alerts: `alert_pair(els)` returns the dismissing button (found by its Cancel or Ignore label) and the confirming one, and fails when it cannot tell them apart.
- `crop.py`: `save(...)` crops at the simulator's 3× scale, draws the rings (#0A84FF, 2.5 pt wide, 3 pt outside the control, the radius of the control's shape + 3) and writes the 2× WebP at quality 88.

Crop to what the step is about: the card or control and its section header, full width (402 pt), nothing of other steps. Leave out anything that shows the environment (the dev host in the booking link, system status bar). Ring the control the step tells the user to tap or fill; for a whole card ring the card.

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
- creating an account, which needs a passkey,
- the client Mini App's signed-in screens (bookings, settings, export, delete account, legal), which run only inside Telegram; their guides keep the `ClientAppScreens` sketches.

## Gotchas

- Run one simulator at a time. Three at once overloaded a 12-core Mac with 38 GB of memory and its disk filled up. A Gradle build beside a run slows it down too.
- An `ActivityIndicator` stays in the tree for every button that can load, so its presence says nothing about loading.
- `find` only matches elements on screen (x 0…402): paged views (the week strip) keep off-screen copies of their cells.
- Write every section for all three languages: find controls by `T(key)` or by the section header above them (`field_below(els, key)`), never by x positions or exact widths, which move with longer Ukrainian and Polish labels.
- Alerts put their buttons side by side in English and stacked in Ukrainian, so a position says nothing about what a button does. Always close an alert with the first button of `alert_pair(els)`. A no-show confirmed by mistake is put back by the next `accounts.py`.
- Clients who booked online have read-only fields; `own_client()` opens one the business added.
- `from cap import *` copies `LANG` once at import: a section reads the language through `sample()` and `T()`, never directly.
- `shot` trims a sliver of the line above (a footnote's descenders) off a full-width crop's top edge.
