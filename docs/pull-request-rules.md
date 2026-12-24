# Pull Request Rules

This guide explains what to include in a pull request for XyPi and how to make a change easy to review.

## What a good pull request contains

- A short summary of what changed.
- A short explanation of why the change is useful or needed.
- Screenshots for any visible change to the app. Include the screen before and after the change when possible. For layout changes, include a dark mode screenshot and a screenshot at the largest font size.
- The exact tests or commands you ran so a reviewer can repeat them.
- A link to related discussion or an issue if one exists.

## Checklist

- [ ] Lint, unit tests, and the debug build pass: `./gradlew lint testDebugUnitTest assembleDebug`.
- [ ] The pull request is small and focused on one topic.
- [ ] There are no unrelated changes, formatting noise, or leftover debug code.
- [ ] User-facing text is in the app's string resources: new strings go to the Indonesian source (`values/strings.xml`) first, translations follow the [language inventory](i18n-inventory.md) admission rules, and `python3 tools/check_i18n.py .` passes when strings or plurals changed.
- [ ] The new code follows the project's best practices, including theme colors, font sizes, and privacy rules.
- [ ] No new library or Android permission was added without maintainer approval.
- [ ] No secrets, signing keys, or local machine files are included.
- [ ] The pull request template is filled in.

## Branch names

Use a short branch name in lowercase with hyphens. Start with the type of change, followed by a short topic. Examples:

- `fix/dropdown-position`
- `feature/session-length-picker`
- `docs/readme-and-guides`

Use one branch for one change. Keep the name clear enough that a reviewer can guess the topic.

## During review

- Explain your choices when a reviewer asks.
- If you change the app's look, add fresh screenshots after the update.
- Keep the pull request up to date with the main branch when needed.
- If the review finds a larger problem than expected, it is fine to split the work into a smaller pull request.
