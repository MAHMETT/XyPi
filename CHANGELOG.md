# Changelog

This changelog is written for everyone, not only developers. It records what changed in each public release of XyPi. Work that is done but not published yet sits under **Unreleased** at the top and is not part of any download until a version number is assigned to it.

## Unreleased

## v0.9.0 - 2026-12-25

### Cache cleaner

- A new **Cache cleaner** page opens from the floating pill. It measures each app's cache size (largest first), so you can see what is using space before cleaning anything. Uncheck an app to exclude it; excluded apps stay in the list.
- Cleaning is optional and manual-first: with the accessibility service off, the cleaner page explains the permission and asks for it in a dialog. The accessibility option also appears in Settings under Permissions & services.
- When you tap Clean, xypi opens each selected app's system info page in turn and taps **Clear cache** there. It only taps after confirming the page belongs to the selected app, and it never taps "Clear storage". A small floating widget stays on screen during cleaning, showing progress with Pause/Continue and Stop buttons; you can drag it out of the way.
- When everything is done, xypi returns to the cleaner page and shows a summary: the total cache size cleaned (counted from the sizes measured just before the run, for apps whose Clear cache tap was verified) and the free storage left.
- Cache sizes come from Android's own statistics, which can lag a few minutes behind reality. Right after cleaning, an app's number in the list may therefore still look old; reopening the cleaner page later shows the updated values.

## v0.8.1 - 2026-12-24

### Search and design

- The Limits and Hidden apps pages in Settings now have a search field, matching the app drawer and the Language page.
- The letter rail's active letter is now a filled circle, and the floating pill at the bottom of the drawer has a refreshed look.

### Under the hood

- Code cleanup only: dead code from the old daily-limit system removed, shared helpers deduplicated, and large files split per component and per page. No behavior change and no new permissions.
- The benchmark build is now minified like the release build, so the downloadable APK is much smaller than before (about 1.6 MB instead of 9.5 MB).

## v0.8.0 - 2026-12-23

### Language

- A new **Language** page in Settings lets you follow your phone's language or choose the app language yourself. Choosing a language by hand is available on Android 13 and newer; older versions follow the phone's language.
- Indonesian stays the fallback language. English is included in this release as a first draft and will be improved after native-speaker review.
- Duration labels such as "1 hour" and "3 days" now use the correct wording for each language, and the time-limit notification follows the language you picked.

## v0.7.4 - 2026-12-23

### What's new in this first public release

XyPi v0.7.4 is the first public release. It brings a calm, text-only home screen and simple tools to help you use distracting apps with more intention.

#### Home screen

- Your apps are shown as a list of words instead of a grid of icons.
- The app list stays in alphabetical order.
- You can mark up to 7 apps as favorites. They appear in a section at the top and stay in the alphabetical list.
- A letter rail on the side lets you jump straight to a letter. You can move it to the left or right side in Settings.
- You can turn on a search bar in Settings when you want to find an app quickly.
- Long-press an app to add or remove a favorite, rename it, hide it, mark it as distracting, or open its app info.
- Hidden apps are kept out of the main list and need your phone's screen lock to open.

#### Mindful pauses and limits

- You can mark any app as distracting.
- Opening a distracting app shows a pause screen, and **Not now** is always available.
- You choose how long a session will last: 15, 30, or 60 minutes, or any custom time from 1 to 120 minutes.
- When a session ends, you can leave the app or extend the session.
- The Screen time page shows usage totals, a 7-day chart, your most used apps, and how much time went to distracting apps.

#### Privacy and calm design

- There is no account, no internet permission, no ads, and no analytics or tracking.
- Your app list, settings, hidden apps, and usage times stay on your phone.
- XyPi uses a dark, calm grouped layout that is easy on the eyes.
- The app uses the Atkinson Hyperlegible font and offers four text sizes, from Small to Very Large.

**Language note:** In v0.7.4 the app screens are in Indonesian. English is finished as a draft but waits for a native-speaker review before it can ship (see Unreleased above). This changelog and the project guides are in English.
