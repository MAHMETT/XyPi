# Commit Rules

This guide explains how to write clear commit messages for XyPi so the project history is easy to follow.

## What a good commit does

- It has one clear purpose.
- It keeps the project working after the change.
- Its message tells a reader what changed and, when needed, why.
- It does not mix unrelated work in one commit.

## Writing the message

- Start with a short summary in the imperative mood, as if you are giving an instruction. For example: "Add session length picker to pause screen".
- Keep the summary under about 72 characters.
- Write the summary in Indonesian or English. Pick one language for the commit and stay consistent with nearby history. The project history mostly uses Indonesian.
- Do not end the summary with a period.
- Leave a blank line after the summary, then explain why the change was made when the reason is not obvious.
- Keep the body wrapped at a comfortable width, around 72 characters per line.
- Avoid vague messages such as "fix stuff", "update", or "changes".

## Good and bad examples

Good:

```text
Add session length picker to pause screen

Offer 15, 30, and 60 minute sessions plus a custom
time from 1 to 120 minutes. The Not now button stays
available on every pause screen.
```

Good:

```text
Remove extra bottom padding on hidden apps card

The empty state sat too close to the screen edge on
small phones. Use the shared page margin instead.
```

Bad:

```text
fixed stuff
```

This says nothing about what changed or why.

Bad:

```text
Fix dropdown, update README, bump version
```

These are separate tasks. Make one commit for each task.

Bad:

```text
i changed the pause screen
```

Use the imperative mood, start with a capital letter, and write a specific summary.

## One task, one commit

- Make one commit for one task, fix, or idea.
- If a change touches code, tests, and documentation for the same task, keep them together in one commit.
- If you notice an unrelated problem, fix it in a separate commit or a separate pull request.
- A commit should leave the project in a working state.

## Before you commit

- Check which files will be included with `git status` and `git diff`.
- Run `./gradlew lint testDebugUnitTest assembleDebug` and make sure it passes.
- Remove debug notes, unused files, and temporary files.
- Never commit secrets, passwords, signing keys, or local machine files. Keystore files, `keystore.properties`, `local.properties`, and build folders are already excluded from Git.
- Make sure the commit contains only the files for this task.
