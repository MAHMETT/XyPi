## Summary

_Describe what changed in one or two sentences._

## Why

_Explain why this change is needed and who it helps._

## Screenshots (UI changes)

_If this changes the app's look, add before and after screenshots in dark mode. Include the largest font size when layout changed. Write "Not a UI change" if this does not apply._

## Tests (exact commands run)

_List the exact commands you ran and whether they passed. Example: `./gradlew lint testDebugUnitTest assembleDebug`._

## Checklist

- [ ] Build and checks pass (`./gradlew lint testDebugUnitTest assembleDebug`).
- [ ] This pull request is small and focused on one topic.
- [ ] No secrets, signing keys, or local machine files are included.
- [ ] User-facing text follows the app's existing style and language. New strings are added to the Indonesian source (`values/strings.xml`) first; translations follow `docs/i18n-inventory.md`, and `python3 tools/check_i18n.py .` passes if strings/plurals changed.
- [ ] Screenshots are included for UI changes.
