<div align="center">

<img src="docs/icon.png" width="112" alt="Expressive Calendar icon"/>

# Expressive Calendar

**A calendar for Android built with Material 3 Expressive.**

Soft morphing shapes, frosted glass, variable type, and your events from the calendars already on your phone.

<br/>

![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-M3%20Expressive-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![License](https://img.shields.io/badge/License-MIT-F9AB00?style=for-the-badge)

<br/>

<a href="https://play.google.com/store/apps/details?id=com.ndev.expressive.calendar"><img src="https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png" alt="Get it on Google Play" height="80"/></a>

**Now available on Google Play**

</div>

---

## Install

- **Google Play (recommended):** [Expressive Calendar on Google Play](https://play.google.com/store/apps/details?id=com.ndev.expressive.calendar). Updates arrive automatically, and you can also check from *Settings → About → Updates*.
- **APK:** every version is also attached to [GitHub Releases](https://github.com/softpixel-in/expressive-calendar/releases). Android won't update a GitHub install from Play (or the other way round) because they're signed differently, so pick one source and stick with it.

## Screenshots

<div align="center">

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/month.webp" width="220" alt="Month view"/><br/><sub><b>Month</b></sub></td>
    <td align="center"><img src="docs/screenshots/week.webp" width="220" alt="Week view"/><br/><sub><b>Week</b></sub></td>
    <td align="center"><img src="docs/screenshots/day.webp" width="220" alt="Day view"/><br/><sub><b>Day</b></sub></td>
    <td align="center"><img src="docs/screenshots/agenda.webp" width="220" alt="Agenda view"/><br/><sub><b>Agenda</b></sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/editor.webp" width="220" alt="New event sheet"/><br/><sub><b>New event</b></sub></td>
    <td align="center"><img src="docs/screenshots/settings.webp" width="220" alt="Settings"/><br/><sub><b>Settings</b></sub></td>
    <td align="center"><img src="docs/screenshots/widgets.webp" width="220" alt="Home-screen widgets page"/><br/><sub><b>Widgets</b></sub></td>
    <td align="center"><img src="docs/screenshots/month-dark.webp" width="220" alt="Month view in dark mode"/><br/><sub><b>Dark mode</b></sub></td>
  </tr>
</table>

</div>

## Highlights

| | |
|---|---|
| <img src="docs/icons/calendar_view_month.svg" width="22" align="center"/> &nbsp;**Four views** | **Month**, **Agenda**, **Day** and **Week**, one tap apart on a floating glass dock |
| <img src="docs/icons/sync.svg" width="22" align="center"/> &nbsp;**Uses your existing calendars** | Reads and writes through Android's `CalendarContract`, so Google, Samsung and local calendars all sync through the accounts you already have. No new account, no cloud of its own |
| <img src="docs/icons/edit_calendar.svg" width="22" align="center"/> &nbsp;**Event editor** | Cancel/Save bottom sheet with date and time pills, repeat rules, reminders and a calendar picker |
| <img src="docs/icons/notifications_active.svg" width="22" align="center"/> &nbsp;**Reminder notifications** | Alerts when a reminder is due, with Snooze, even on phones with no other calendar app (e.g. GrapheneOS). Stays off automatically if Google or Samsung Calendar already shows them |
| <img src="docs/icons/celebration.svg" width="22" align="center"/> &nbsp;**Public holidays** | For as many countries as you like, fetched from [Nager.Date](https://date.nager.at) and cached per country and year. A holiday shared by several countries shows once |
| <img src="docs/icons/backup.svg" width="22" align="center"/> &nbsp;**Backup** | Export calendars to an `.ics` file and import one back, from this app or Google Calendar, Thunderbird, Etar… Repeating events, time zones and reminders carry over; re-importing never duplicates |
| <img src="docs/icons/widgets.svg" width="22" align="center"/> &nbsp;**Home screen widget** | The month at a glance, with holidays and events |
| <img src="docs/icons/palette.svg" width="22" align="center"/> &nbsp;**10 colour themes** | Wallpaper-based dynamic colour plus 9 presets: *Concept, Violet, Coral, Ember, Citron, Forest, Lagoon, Azure, Fuchsia* |
| <img src="docs/icons/dark_mode.svg" width="22" align="center"/> &nbsp;**Dark mode** | System, Light or Dark, with an optional pure-black AMOLED mode |
| <img src="docs/icons/text_fields.svg" width="22" align="center"/> &nbsp;**Google Sans Flex** | A variable font with optical sizing, so headings look right at every size |
| <img src="docs/icons/interests.svg" width="22" align="center"/> &nbsp;**Expressive shapes** | `MaterialShapes` (Cookie, Sunny, Soft Burst) and springy press feedback throughout |

## Settings

- **Week starts on:** system default, Saturday, Sunday or Monday
- **Default view:** Month, Agenda, Week or Day
- **Default reminder:** none, at start, or anywhere from 5 minutes to 1 week before
- **Reminder notifications:** automatic (on unless another calendar app shows reminders), or forced on/off
- **Week numbers:** on or off
- **Holidays:** on or off, and any number of countries (searchable, with flags), or automatic from the phone's region
- **Backup:** import and export `.ics` files
- **Calendars:** choose which device calendars to show, grouped by account, with search and Show all / Hide all
- **Updates:** check for a new version on Google Play and install it without leaving the app

## Permissions

| Permission | Why |
|---|---|
| `READ_CALENDAR` / `WRITE_CALENDAR` | To show, create and edit events in your device calendars |
| `POST_NOTIFICATIONS` | To show reminder notifications (asked for only when they're on) |
| `USE_EXACT_ALARM` | So a 10-minute snooze rings after 10 minutes, not 17 |
| `INTERNET` | Only to download public holiday lists from `date.nager.at` |

There are no analytics, no ads and no trackers.

## Getting started

### Requirements

- Android Studio (recent canary or preview that supports **AGP 9.2**)
- JDK 17+
- A device or emulator running **Android 8.0 (API 26)** or later

### Build and run

```bash
git clone https://github.com/softpixel-in/expressive-calendar.git
cd expressive-calendar
./gradlew installDebug
```

The debug build installs as `com.ndev.expressive.calendar.debug`, so it can sit next to a release build.

### Release build

Signing is read from a git-ignored `keystore.properties` in the project root:

```properties
storeFile=/path/to/release.jks
storePassword=••••••
keyAlias=••••••
keyPassword=••••••
```

```bash
./gradlew assembleRelease
```

If `keystore.properties` is missing, the release build is signed with the debug key so it still installs. R8 minification and resource shrinking are on.

## Project structure

Code is grouped by feature:

```
app/src/main/java/app/expressivecalendar/
├── data/        # Calendar provider, holidays, .ics backup, settings
├── notify/      # Reminder notifications
├── widget/      # Home-screen widgets (shared helpers in WidgetKit.kt)
└── ui/
    ├── designsystem/   # Theme, palettes, glass and press effects
    ├── shell/          # App scaffold, dock, top bar
    ├── calendar/       # Month, Week, Day, Agenda and shared timeline maths
    ├── event/          # Event detail and editor sheets
    └── settings/       # Settings and its sub-pages
```

See [CONTRIBUTING.md](CONTRIBUTING.md) for the full layout, where new code should go, and how to run the checks.

## Contributing

Contributions are welcome. Read [CONTRIBUTING.md](CONTRIBUTING.md) to get set up. Every pull request is checked by CI (ktlint, unit tests and a debug build).

## Tech stack

- **Kotlin 2.4** and **Jetpack Compose** (alpha Compose BOM `2026.07.01`)
- **Material 3 `1.5.0-alpha25`**, which provides the expressive components
- **AndroidX Graphics Shapes** for shape morphing
- **DataStore Preferences** for settings
- **AGP 9.2** with built-in Kotlin support

> [!NOTE]
> The project uses the **alpha** Compose BOM on purpose. Stable Material 3 ships the expressive theming but not the expressive components, and mixing an alpha `material3` with the stable BOM pulls in mismatched Compose versions. See `gradle/libs.versions.toml` for details.

## Credits

- **[Rayane Bouafia](LICENSE)**, for the original *Expressive Clock* design system and theming this app is built on
- **Google**, for [Material 3 Expressive](https://m3.material.io/) and the [Google Sans Flex](https://fonts.google.com/specimen/Google+Sans+Flex) typeface (SIL OFL 1.1)
- **[Nager.Date](https://date.nager.at)** by Tino Hager, for the free public holiday API
- **The Android Open Source Project** and **JetBrains**, for Jetpack Compose, AndroidX and Kotlin

See [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md) for full attributions.

## License

Released under the [MIT License](LICENSE).

Bundled fonts are under the SIL Open Font License 1.1. See [THIRD-PARTY-NOTICES.md](THIRD-PARTY-NOTICES.md) and [`licenses/`](licenses/).

<div align="center">
<br/>
<sub>Made with Jetpack Compose by <a href="https://softpixel.in">softpixel</a>, an app and web studio in Hyderabad · <a href="https://softpixel.in/work/expressive-calendar/">Case study</a></sub>
</div>
