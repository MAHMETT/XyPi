# Best Practices

This guide collects everyday rules for working on XyPi so the app stays calm, private, and easy to use.

## Keep changes small and focused

- Solve one clear problem per change.
- Read the task and the files you will touch before editing.
- Avoid unrelated cleanup in the same change.
- Prefer reusing existing helpers and components over adding new ones.
- If a requirement is unclear, ask before building on a guess.

## Test time and session logic

- Any logic that counts time, resets a day, calculates remaining time, or ends a session needs unit tests.
- Run `./gradlew lint testDebugUnitTest assembleDebug` before you finish.
- Add or update tests when you change behavior.
- Do not say something was tested on a phone unless it was actually tested on a phone.

## Keep UI text and theme consistent

- Put every user-facing text in `app/src/main/res/values/strings.xml` first: Indonesian is the last-resort fallback. Translations live in `values-<locale>/` and may only ship when complete and reviewed by a native speaker (see the [language inventory](i18n-inventory.md)). Add new strings to the Indonesian source first, then translate them in batches. Never translate `app_name`.
- After touching strings or plurals, run `python3 tools/check_i18n.py .` and make it pass.
- Use colors, sizes, spacing, and fonts from `ui/theme`. Do not hard-code new colors or sizes in a screen.
- Reuse the existing cards, rows, and menus so screens look and feel the same.
- Respect the user's font size choice. Check that text and buttons still fit at the largest size and at 200% system font scale.
- Make controls work with TalkBack. Give icons and switches clear labels, and make sure the selected or expanded state is announced.
- Include a dark preview when a screen is changed.

## Protect privacy

- XyPi has no internet permission, no ads, no analytics, and no tracking. Keep it that way.
- User data stays on the device. Do not send app lists, usage times, settings, or hidden apps anywhere.
- Do not log personal information.
- Ask users only for the Android permissions a feature truly needs, and explain why the permission is needed.

## Keep the product calm

- The home screen uses app names as words. Do not show app icons in the XyPi interface.
- XyPi still works as a launcher if optional permissions are skipped. Keep the basic launcher useful on its own.
- New features should be simple, quiet, and easy to understand.
- Every pause screen keeps **Not now** available.

## Libraries, permissions, and approval

- Do not add a new library or Android permission without maintainer approval.
- Do not add a service that runs in the background unless the feature needs it and the maintainer approves.
- Check whether an existing part of the project or the Android platform already solves the problem first.

## Git and documentation

- Follow the [commit rules](commit-rules.md) and the [pull request rules](pull-request-rules.md).
- Never commit signing keys, passwords, `local.properties`, or build output.
- Update docs when behavior, setup steps, or rules change.
- Follow the [release rules](release-rules.md) and [tag rules](tag-rules.md) when publishing.
