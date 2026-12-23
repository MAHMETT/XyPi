# Release Rules

This guide explains how a new XyPi version is prepared, checked, and shared on GitHub.

## Before you begin

- Decide the new version number using the [tag rules](tag-rules.md).
- The current public release is **v0.7.4**. A small fix after it would be `v0.7.5`.
- A release must be built from a clean working tree with all checks passing.

## Step by step

### 1. Update the version

In `app/build.gradle.kts`, update `versionName` and `versionCode` together.

- `versionName` holds the version without a `v`, for example `"0.7.5"`.
- `versionCode` must be larger than the previous release. The current release uses `74` for `0.7.4`.
- Never reuse a version number.

### 2. Update the changelog

- Add a new section at the top of [CHANGELOG.md](../CHANGELOG.md) with the heading `## vX.Y.Z - YYYY-MM-DD`.
- Write the notes in plain English for everyone, not only developers.
- Group changes under simple headings and describe what a person using the app will notice.

### 3. Run the full check

Run the complete local check and make sure every part passes:

```bash
./gradlew lint testDebugUnitTest assembleDebug
python3 tools/check_i18n.py .
```

Only locales marked `admitted` in the [language inventory](i18n-inventory.md) may ship in a release. A locale that is still a candidate (for example a draft waiting for native review) must be removed from the release build or the release must wait.

### 4. Build the APK for GitHub

Until a store signing key exists, the public test APK is built with the benchmark variant:

```bash
./gradlew assembleBenchmark
```

The benchmark variant is close to a release build and can be installed on a phone, but it is signed with the debug key. Do not publish the plain debug APK from `assembleDebug` as a release download. If a real store signing key is set up later, the maintainer should decide how to sign and publish release builds.

### 5. Create the checksum file

Create a SHA-256 checksum file for every APK attached to the release. For example:

```bash
sha256sum XyPi-v0.7.5.apk > XyPi-v0.7.5.apk.sha256
```

Use the actual file name of the APK. Keep the checksum file next to the APK in the release assets so people can check their download.

### 6. Create the tag

Create an annotated tag on the release commit:

```bash
git tag -a v0.7.5 -m "XyPi v0.7.5"
git push origin v0.7.5
```

The tag must match the version in `versionName` with a `v` in front. See the [tag rules](tag-rules.md).

### 7. Create the GitHub release

1. Open the repository's Releases page and choose **Draft a new release**.
2. Choose the tag you just created, for example `v0.7.5`.
3. Use the tag as the release title, for example `XyPi v0.7.5`.
4. Paste plain-language release notes based on the new changelog section. Explain what is new and anything a user should know before installing.
5. Attach the APK and its checksum file.
6. Publish the release and open the public page to check that the notes and files look right.

## Rules that must not be broken

- Never move, delete, or reuse a published tag.
- If a release has a problem, fix it in a new patch release with a new tag.
- Do not attach signing keys, passwords, or local files to a release.
- Every release must have a matching entry in `CHANGELOG.md`.

## Release checklist

- [ ] `versionName` and `versionCode` are updated together.
- [ ] `CHANGELOG.md` has a plain-language section for this version.
- [ ] `./gradlew lint testDebugUnitTest assembleDebug` and `python3 tools/check_i18n.py .` pass.
- [ ] Every locale in the build is `admitted` in `docs/i18n-inventory.md` (complete translation plus recorded native reviewer).
- [ ] The benchmark APK is built and has been tried on a phone when possible.
- [ ] The APK checksum file is created.
- [ ] The annotated tag `vX.Y.Z` exists and has not been used before.
- [ ] The GitHub release has clear notes and both the APK and checksum attached.
