# Tag Rules

This guide explains how XyPi version numbers and Git tags work, and when each number should change.

## Version number format

XyPi uses three numbers in the form `MAJOR.MINOR.PATCH`.

The current release is **0.7.4**:

- `0` is the major number.
- `7` is the minor number.
- `4` is the patch number.

The version in `app/build.gradle.kts` has no `v`, so it reads `"0.7.4"`. The Git tag and GitHub release title add a `v`, so they read `v0.7.4`.

## When to change each number

| Number | When to change it | Example |
| --- | --- | --- |
| MAJOR | For a big milestone or a change that may alter how people use the app or their data. XyPi stays at `0` while it is in early public release. | `1.0.0` |
| MINOR | For new features and noticeable improvements that are backward compatible. | `0.7.4` to `0.8.0` |
| PATCH | For bug fixes, small improvements, and text corrections. | `0.7.4` to `0.7.5` |

Reset the lower numbers to `0` when you raise a higher number. For example, `0.7.4` becomes `0.8.0` for a new feature release, not `0.8.4`.

If you are unsure which number to change, choose the smaller one and ask the maintainer.

## Tag format

- Tags always start with `v`, for example `v0.7.4`.
- Use an annotated tag. It records who made the tag, when, and a short message.
- Create the tag on the commit that contains the version update and changelog entry.

Example for the current release:

```bash
git tag -a v0.7.4 -m "XyPi v0.7.4"
git push origin v0.7.4
```

Before creating a tag, check that it does not already exist:

```bash
git tag --list "v0.7.4"
```

An empty result means the name is free to use.

## Tags are permanent

- Once a release is published, never move, delete, or reuse its tag.
- Do not point an old tag at a new commit.
- If a release needs a fix, create a new patch version and a new tag, for example `v0.7.5`.
- Keep the tag, the GitHub release title, the changelog heading, and `versionName` in agreement.
- Every release gets one tag.
