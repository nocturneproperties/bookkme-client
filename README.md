# BookkMe

[![Platforms](https://img.shields.io/badge/platforms-Android%20%7C%20iOS%20%7C%20Web-informational)](#the-apps)
[![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin%20Multiplatform-2.4-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/docs/multiplatform.html)
[![License: FSL-1.1-ALv2](https://img.shields.io/badge/license-FSL--1.1--ALv2-blue)](LICENSE)

**BookkMe** is a source-available booking app for small businesses that work by appointment: salons, studios, clinics, tutors, repair shops. The business runs its day from a phone, and its clients book through a link, with no app to download.

[Website](https://bookkme.com) · [Guides](https://bookkme.com/guides) · [For clients](https://bookkme.com/clients) · [Server source](https://github.com/nocturneproperties/bookkme)

## Contents

- [The apps](#the-apps)
- [Features](#features)
- [Download](#download)
- [Privacy and GDPR](#privacy-and-gdpr)
- [Security](#security)
- [Ways to use BookkMe](#ways-to-use-bookkme)
- [Building](#building)
- [Tech stack](#tech-stack)
- [Project structure](#project-structure)
- [Documentation](#documentation)
- [Contributing](#contributing)
- [License](#license)

## The apps

This repository holds every BookkMe client. The backend lives in a [separate repository](https://github.com/nocturneproperties/bookkme).

| App | For | Platform | Source |
|---|---|---|---|
| **Business app** | Owners and their staff | Android (Jetpack Compose) and iOS (SwiftUI) | [`apps/androidApp`](apps/androidApp), [`apps/iosApp`](apps/iosApp) |
| **Client web app** | People who book | Telegram Mini App on `app.bookkme.com`; booking in the browser comes later | [`apps/client`](apps/client) |
| **Website** | Everyone | `bookkme.com`: landing pages, step-by-step guides and legal documents | [`apps/site`](apps/site) |

All of them are written in Kotlin Multiplatform and share the same business logic, data layer and screen state.

## Features

### For business owners and staff

- **Appointments**: a day view with the whole week in sight. Create, reschedule, complete or cancel an appointment with a reason the client receives, mark no-shows, and browse the full history with filters.
- **Booking requests**: approve or decline each request, or switch on auto-approve. Add a buffer between visits and a note clients read before they book.
- **Booking link**: one link for an Instagram bio, a map listing or a chat. It opens the business's booking page.
- **Clients**: people who book online appear in the list on their own. Add walk-ins and phone bookings by hand, or import them from the phone's contacts.
- **Services**: durations and prices in the business's currency, sorted into groups, each provided by the employees you choose. Clients can book several services in one visit.
- **Team**: invite employees with a code and give each their own services, work hours and days off. Choose what each person may see and change, and suspend or reinstate access at any time.
- **Analytics**: appointments, revenue, team and client figures for the period you pick, including clients who stopped coming.
- **Reminders**: appointment reminders for clients and staff, and a summary of the day ahead.
- **Works offline**: everything already loaded stays readable without a connection.
- **Several businesses**: switch between them from the dashboard.
- **Plugins**: turn on optional features, such as online booking, only when you need them.
- **Business data export**: download a full copy of the business's data whenever you want.

### For clients

- **Booking without an app**: open the business's link, pick services, a specialist and a time, and send a request. The business confirms it.
- **My bookings**: upcoming and past bookings in one list, with the option to withdraw a request that is still pending.
- **Sign-in with Telegram**: no password to create or remember.

### For everyone

- **Password-free sign-in** with passkeys in the business app.
- **Notifications** about new bookings, changes and cancellations, with settings for each channel.
- **Privacy controls**: export your personal data, choose whether to send crash reports, or delete your account.
- **Light and dark themes.**
- **Languages**: the business app is available in English, Ukrainian, Polish and Russian; the client web app and the website in English, Ukrainian and Polish.

Each task is described step by step in the [guides](https://bookkme.com/guides).

## Download

The business app is coming soon to the App Store and Google Play. Until then, you can [build it yourself](#building).

Clients have nothing to download: they book through the business's link.

## Privacy and GDPR

BookkMe handles personal data of business owners, their employees and their clients, so privacy is built into the apps rather than added on:

- **Right of access and data portability**: anyone can export a copy of their personal data. Business owners can export all of their business's data (profile, services, employees, clients, appointments and requests) as a JSON file, straight from the app.
- **Right to erasure**: users can delete their account, and businesses can delete individual clients.
- **Storage limitation**: each business chooses how long client details on finished appointments and requests are kept (12–120 months). After that, they are anonymized or deleted.
- **Transparent legal documents**: at sign-up, new users accept the Terms of Service and confirm they have read the Privacy Policy. Reading the policy is recorded as receipt of information, never as consent to processing. Businesses also accept the Data Processing Agreement. When a document changes, the new version is marked for review under **Settings → Privacy**.
- **No tracking**: there is no usage analytics or advertising SDK, and advertising-ID permissions are removed from the Android app. The Analytics screen shows a business its own figures; it does not track the people who use the app.
- **Optional crash reporting**: crash reports go to Firebase Crashlytics and contain only technical details about the error and the device, not names, emails, business or client data. They are off by default and can be turned on or off at any time under **Settings → Privacy**.
- **Contacts stay on the device**: importing clients from the phone's contacts asks for permission first and uploads only the contacts you select.

The documents that apply to the hosted service are published on the website: [Privacy Policy](https://bookkme.com/privacy), [Terms of Service](https://bookkme.com/terms) and [Data Processing Agreement](https://bookkme.com/dpa).

### If you self-host

When you run BookkMe for your own business, you are the **data controller** for the personal data it holds, including your clients' data. You are responsible for publishing your own Privacy Policy and Terms, choosing where your server and Firebase project are hosted, signing data processing agreements with your providers, and responding to requests from the people whose data you hold. The features above help you meet these obligations, but they don't do it for you.

## Security

- **No passwords**: the business app signs in with passkeys, which can't be phished, reused or leaked in a password breach. The Telegram Mini App signs in with the Telegram account it is opened from.
- **Extra confirmation for sensitive actions**: deleting an account, deleting a client, and exporting personal or business data each require a fresh passkey confirmation. In the Mini App, account deletion and the personal data export are confirmed in the chat with the BookkMe bot.
- **Verified email changes**: a new email address only takes effect after it is confirmed with a code sent to it.
- **Role-based access**: each employee sees and changes only what their permissions allow, only the owner can export the business's data, and suspended employees lose access to the business immediately.
- **Encrypted on the device**: the business app encrypts its database (SQLCipher) and the sign-in tokens with keys that stay on the phone, in the Android Keystore or the iOS Keychain. Neither the data nor the keys go into phone backups or device transfers. The Mini App encrypts its database in the browser with a key it gets from the server after each sign-in and never stores, and keeps the sign-in tokens only in memory.
- **Clean sign-out**: signing out clears the sign-in session and the business data cached on the device, and overwrites it.

### Reporting a vulnerability

If you find a security issue, **please don't open a public issue.** Report it privately, either with GitHub's **Report a vulnerability** button on this repository's **Security** tab or by email to [security@bookkme.com](mailto:security@bookkme.com), and give us a reasonable time to fix it before you disclose it publicly. The policy is at [bookkme.com/contact](https://bookkme.com/contact#security).

## Ways to use BookkMe

### 1. Self-host it for your own business

The license explicitly allows you to run BookkMe for your own business, with your employees and your own clients using it: see [`LICENSE-SELF-HOSTING.md`](LICENSE-SELF-HOSTING.md). You can also have a hosting provider or IT contractor run it on your behalf.

The apps in this repository are clients: they need a BookkMe backend to talk to. Its source is in [nocturneproperties/bookkme](https://github.com/nocturneproperties/bookkme). Once you have one running, point the apps at it (see [Connect to your own server](#3-connect-to-your-own-server)) and build them as described below.

### 2. Study it, modify it, learn from it

You are free to read the code, change it, and run it for internal use, education, and research. The project is a complete, real-world Kotlin Multiplatform codebase, so it is also a practical reference for sharing logic between Android, iOS and the web.

### What you can't do

You may not offer BookkMe, or a product built from it, to *other* businesses: as a hosted service, as software you sell, or as part of a booking platform or marketplace. See [License](#license) for details.

## Building

### Requirements

| To build | You need |
|---|---|
| Android app | macOS, Linux or Windows with **JDK 21** and the latest stable **Android Studio**. The app runs on Android 9 (API 28) and later. |
| iOS app | Additionally, an **Apple silicon Mac** with **Xcode**. The app runs on iOS 18.4 and later; Intel-Mac simulators are not supported. |
| Website and client web app | **JDK 21** only. Gradle downloads Node.js and the npm packages. |
| Push notifications and crash reporting | Your own **Firebase project**. |

### 1. Get the code

```bash
git clone https://github.com/nocturneproperties/bookkme-client.git
cd bookkme-client
```

### 2. Add your local configuration

These files are machine- or owner-specific and are not part of the repository. Create them before the first build of the mobile apps:

| File | What it is |
|---|---|
| `local.properties` | Path to your Android SDK, e.g. `sdk.dir=/Users/you/Library/Android/sdk`. Android Studio creates it on first open. |
| `apps/androidApp/keystore.properties` | Signing keys of the `dev` and `stage` flavors: `debugKeyAlias`, `debugKeyPassword`, `debugStoreFile`, `debugStorePassword` (dev) and the same four `stage*` keys. Point the store files at keystores you generate yourself. |
| `apps/androidApp/keystore.release.properties` | Signing key of the `prod` flavor, needed only for prod builds: `prodKeyAlias`, `prodKeyPassword`, `prodStoreFile` (`keystore/production.jks` when left out), `prodStorePassword`. CI creates it from the `ANDROID_RELEASE_KEYSTORE_PROPERTIES_FILE` secret (base64). |
| `apps/androidApp/google-services.json` | Firebase config for the Android app, downloaded from your Firebase project. It needs an Android app for every flavor you build: `me.bookk.android` (prod), `me.bookk.android.dev` and `me.bookk.android.stage`. |
| `apps/iosApp/iosApp/Firebase/Dev/GoogleService-Info.plist`<br>`apps/iosApp/iosApp/Firebase/Stage/GoogleService-Info.plist`<br>`apps/iosApp/iosApp/Firebase/Prod/GoogleService-Info.plist` | Firebase config for the iOS app, one per build flavor. |

### 3. Connect to your own server

The addresses are set per build variant in [`shared/common/build.gradle.kts`](shared/common/build.gradle.kts):

| Field | What it is |
|---|---|
| `BASE_URL` | Your backend's API, e.g. `https://booking.example.com/api`. |
| `SITE_URL` | Your copy of the website, which the apps link to for guides and legal documents. |
| `CLIENT_APP_URL` | The host of the client web app. Booking links are built from it. |
| `TELEGRAM_BOT_USERNAME` | The Telegram bot that hosts your Mini App. |

Sign-in uses passkeys, which are tied to a domain: the apps use the last two labels of `BASE_URL`'s host (`app.bookkme.com` → `bookkme.com`), which must match your server's `APPLICATION_DOMAIN_NAME`. To use them with your own server:

- update the associated domains (`webcredentials:`) in `apps/iosApp/dev.entitlements`, `apps/iosApp/stage.entitlements` and `apps/iosApp/prod.entitlements` to your domain, and
- publish the matching Digital Asset Links (Android) and Apple App Site Association (iOS) files on that domain, listing your app ID and signing certificate.

If you publish your own build, also change the application ID (`ROOT_PACKAGE` in [`ApplicationConfig.kt`](build-src/src/main/kotlin/build_src/constants/ApplicationConfig.kt)) and the iOS bundle identifier.

### 4. Build and run

**Android**: open the project in Android Studio and run the `androidApp` configuration, or build from the command line:

```bash
./gradlew :androidApp:assembleDevDebug     # development build
./gradlew :androidApp:assembleStageRelease # staging build, signed with the stage key
./gradlew :androidApp:assembleProdRelease  # release build, signed with the prod key
./gradlew :androidApp:bundleProdRelease    # the same as an app bundle, for Google Play
```

**iOS**: open `apps/iosApp/iosApp.xcodeproj` in Xcode, pick your signing team, and run. The shared Kotlin code is compiled as part of the Xcode build.

**Website**: runs locally at http://localhost:8080. It calls no API, so it needs no build flavor.

```bash
./gradlew :site:kobwebStart -t   # dev server, rebuilds on change
./gradlew :site:kobwebStop
```

**Client web app**: runs locally at http://localhost:8081, next to the website. It calls the API, so pass the build flavor.

```bash
./gradlew :client:kobwebStart -t -Pbuildkonfig.flavor=devDebug
./gradlew :client:kobwebStop
```

### Run the tests

```bash
./gradlew test testAndroidHostTest   # Android app and shared logic, on the JVM
./gradlew jsNodeTest                 # modules compiled for the web, on Node.js
```

### Check the formatting

```bash
./gradlew spotlessApply spotlessCheck
```

### Release BookkMe

Pushing a tag builds and publishes a release:

| Tag | Releases |
|---|---|
| `mobile-vX.Y.Z` | The Android and iOS apps |
| `webapp-vX.Y.Z` | The client web app |
| `site-vX.Y.Z` | The website |

**Before you push the tag, check the legal texts.** Go through what changed since the last release of that app:

1. If a change affects the privacy policy, the terms or the data processing agreement, its text must already be drafted. [Notice that the texts are affected](https://github.com/nocturneproperties/bookkme/blob/main/docs/legal/updating.md#1-notice-that-the-texts-are-affected) lists what counts, such as a new SDK, device permission or data stored on the device.
2. Check whether the release has to wait for the text, or the text for the release: [Choose the effective date](https://github.com/nocturneproperties/bookkme/blob/main/docs/legal/updating.md#5-choose-the-effective-date).

## Tech stack

| Area | What is used |
|---|---|
| Language | Kotlin 2.4 (Multiplatform), Swift for the iOS UI |
| UI | Jetpack Compose with Navigation 3 on Android, SwiftUI on iOS, [Kobweb](https://kobweb.varabyte.com) (Compose HTML + Silk) on the web |
| Dependency injection | Koin |
| Networking | Ktor client with protobuf serialization |
| Local storage | Room 3 on SQLite (SQLite WASM on the web), Jetpack DataStore for preferences |
| Resources and translations | moko-resources |
| Tests | kotlin.test with Mokkery, run on the JVM and on Node.js |
| Services | Firebase Cloud Messaging and Crashlytics (optional, off by default) |

## Project structure

Business logic, data handling and screen state are written once in `commonMain`. Only the UI is written per platform, as a thin layer that renders the shared state.

```
apps/          The applications
  androidApp/  Android app
  iosApp/      iOS app
  site/        Website (Kobweb, Kotlin/JS)
  client/      Client web app: the Telegram Mini App (Kobweb, Kotlin/JS)
shared/        Wiring that puts the shared modules together
feature/       One folder per feature, each split into presentation, domain and data:
               analytics, appointments, authorization, booking, business,
               clients, dashboard, employees, services, settings
core/          Base building blocks: ViewModel, data sources, navigation
designsystem/  UI components and UI state for Android, iOS and the web
database/      Local Room databases: the shared schema, the business app's
               database and the client web app's database
library/       Small reusable modules: cache, credentials, files, money,
               notifications, permissions, telegram, validation, …
build-src/     Gradle convention plugins and build constants
docs/          Database diagrams, operation flow diagrams, web and
               translation guidelines
```

## Documentation

| Document | What it covers |
|---|---|
| [`AGENTS.md`](AGENTS.md) | The conventions the codebase follows: how screens, use cases, data sources and tests are put together |
| [`docs/web.md`](docs/web.md) | The web target: the JS runtime and the web design system shared by both web apps |
| [`apps/site/README.md`](apps/site/README.md) | The website |
| [`apps/client/README.md`](apps/client/README.md) | The client web app and the Telegram Mini App |
| [`docs/database/`](docs/database/README.md) | ER diagrams of the local databases and the stored preferences |
| [`docs/operations/`](docs/operations/README.md) | One flow diagram per use case: network calls, cache writes and error mapping |
| [`docs/translations.md`](docs/translations.md) | Voice, grammar and glossary for every language the apps ship in |

## Contributing

Thank you for your interest in BookkMe! **We do not accept code contributions**: pull requests will not be reviewed or merged.

Bug reports and feature ideas are welcome as [issues](https://github.com/nocturneproperties/bookkme-client/issues/new/choose). For help with your account or with using the app, [contact support](https://bookkme.com/contact) instead.

You are also welcome to fork the project and adapt it for your own business within the terms of the license.

## License

BookkMe is **source-available** under the **Functional Source License, Version 1.1, ALv2 Future License** (`FSL-1.1-ALv2`), see [`LICENSE`](LICENSE), plus an [additional permission for self-hosting](LICENSE-SELF-HOSTING.md).

- **Allowed:** reading, modifying and running the code for any purpose other than a competing product: internal use, non-commercial education and research, and self-hosting BookkMe to take bookings for your own business, with your own clients booking through it.
- **Not allowed:** offering BookkMe, or a product built from it, to other businesses, whether as a hosted service, as software you sell, or as part of a booking platform.
- **Becomes Apache 2.0 after two years:** each version is also licensed under the Apache License, Version 2.0 from the second anniversary of its release.
- **Earlier versions stay Apache 2.0:** versions published before the switch to FSL (every commit whose `LICENSE` file is the Apache License) were released under the Apache License, Version 2.0 and remain available under it.
