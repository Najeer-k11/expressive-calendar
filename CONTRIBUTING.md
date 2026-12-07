# Contributing to Expressive Calendar

Thanks for helping out! Bug reports, ideas and pull requests are all welcome.

## Before you start

- **Bugs:** open an issue with your device, Android version and steps to reproduce. Screenshots help a lot.
- **Bigger changes** (a new screen, a new dependency, a redesign): open an issue first so we can agree on the approach before you spend time on it.
- **Small fixes** (typos, crashes, layout glitches): just send a pull request.

## Setting up

You need a recent Android Studio that supports **AGP 9.2**. Gradle downloads JDK 25 for the build by itself.

```bash
git clone https://github.com/softpixel-in/expressive-calendar.git
cd expressive-calendar
./gradlew installDebug
```

The debug build installs as `com.ndev.expressive.calendar.debug`, so it sits next to the release app.

## Checks

CI runs these on every pull request. Run them locally before you push:

```bash
./gradlew ktlintFormat        # fix formatting
./gradlew ktlintCheck         # style check (what CI runs)
./gradlew testDebugUnitTest   # unit tests
./gradlew assembleDebug       # build
```

Formatting rules live in [`.editorconfig`](.editorconfig) (ktlint, Android Studio style, 140 columns). Android Studio picks them up automatically.

If you use `git blame`, run `git config blame.ignoreRevsFile .git-blame-ignore-revs` once so the bulk formatting commit is skipped.

## How the code is organised

Code is grouped by feature, so everything for one part of the app sits in one folder.

```
app/src/main/java/app/expressivecalendar/
├── MainActivity.kt
├── data/                       # No Compose in here
│   ├── calendar/               # CalendarContract reads and writes, EventInstance
│   ├── holidays/               # Holiday fetching, caching and merging
│   ├── backup/                 # .ics import/export
│   └── settings/               # DataStore-backed preferences
├── notify/                     # Reminder notifications
├── util/                       # Small pure helpers (week maths)
├── widget/                     # Home-screen widgets
│   ├── WidgetKit.kt            # Shared colours, fonts, shapes, intents, AsyncWidgetProvider
│   └── *WidgetProvider.kt      # One file per widget
└── ui/
    ├── CalendarViewModel.kt    # App-wide state
    ├── designsystem/           # Theme, palettes, type, glass and press effects
    ├── format/                 # Date and time labels
    ├── shell/                  # App scaffold, dock, top bar, permission screen
    ├── calendar/
    │   ├── CalendarComponents.kt   # Tiles and controls shared by the views
    │   ├── month/ week/ day/ agenda/
    │   └── timeline/           # Hour-grid maths: overlap lanes, spans, row packing
    ├── event/                  # Event detail and editor sheets
    └── settings/               # Settings router, home page, rows, sub-pages
```

### Where does new code go?

- **A piece of UI used by one screen** stays in that screen's file, marked `private`.
- **Used by several screens in one feature** goes in that feature's `*Components.kt` (for example `ui/calendar/CalendarComponents.kt` or `ui/settings/SettingsComponents.kt`).
- **Used across features** goes in `ui/designsystem/`.
- **Logic that doesn't need Compose or Android** (date maths, layout maths, parsing) goes in a plain function, outside the composable, with a unit test. See `ui/calendar/timeline/` and `util/` for examples.
- **Widgets** should build on `WidgetKit` and `AsyncWidgetProvider` rather than copying colours, fonts or the render loop.

Try to keep files under about 400 lines. If a file is getting bigger, split it by responsibility.

## Design

The app follows **Material 3 Expressive**. A few conventions to keep it consistent:

- Selectors and chips are **pills**; unselected ones are grey.
- Settings pickers open as **full sub-screens**, not dialogs or bottom sheets.
- Use the app's press effect (`luminousElasticClickable`) for tappable surfaces.
- Check every UI change in both **light and dark** mode.

## Tests

Unit tests live in `app/src/test/`, mirroring the main package layout. Builders for test events are in `testing/Fixtures.kt`:

```kotlin
val e = timed(day, "09:00", "10:30")
val trip = allDay(day, day.plusDays(2))
```

Tests that format dates set `Locale.US` first so they pass on any machine.

## Pull requests

- Keep each pull request to one change. Small ones get reviewed faster.
- Describe what you changed and how you tested it. The template will prompt you.
- Include screenshots for UI changes.
- Make sure CI is green.

By contributing, you agree that your contributions are licensed under the project's [license](LICENSE).
