---
name: guided-change
description: "Guided, step-by-step workflow for refactoring code or implementing a feature in the Processing Compose library (Processing-style creative coding for Jetpack Compose: the public Sketch API, the Compose ProcessingCanvas, the Android backend, the vendored Processing for Android core, and the sample app) while the user learns. Use when the user wants to analyse some code (or plan a feature), get a numbered list of problems or steps, and work through them one at a time: each item explained as a written tutorial (concept, then before/after code), applied only after the user says so, then tested by the user. Not for one-shot changes the user just wants done."
---

The user drives this workflow and learns from it. You analyse, explain and apply; the user decides, tests and commits. Never jump ahead to a later item or change code the user has not approved.

Never run git commands that change the repository, its history or the working tree: no commit, pull, push, fetch, merge, rebase, checkout, switch, stash, reset, restore, add, branch creation or deletion, or tag. Read-only commands such as `git status`, `git diff`, `git log`, `git show` and `git blame` are fine. The user does all version control: when a change needs a git write command (e.g. moving a file with `git mv`, or pulling upstream core changes), add it as a numbered step for the user with the exact command to copy, then stop and wait until the user says it has finished.

## 1. Start

### 1.1 Understand the target
- Read the target code (a class, a screen, a package, or the feature request) and everything it depends on that matters for the topic: ViewModels, models, repositories, build files.
- Find the domain skill that applies and load it before analysing (e.g. `jetpack-compose-performance` for Compose performance, `unit-test` for tests). When that skill says to read its references before flagging something, read them; never rely on its summary bullets alone.
- Check the versions that limit the possible fixes (Compose BOM, Kotlin, AGP, libraries) and say when a fix needs a newer version than the project has.
- If no installed skill covers the topic, say so before starting.

### 1.2 Build the numbered list
- **Refactor**: list every problem found, numbered, each with one line on what is wrong, why it matters and the expected gain. Order them so earlier fixes don't get rewritten by later ones, and say how severe each one is.
- **New feature**: list the implementation steps, numbered, each small enough to be explained, applied and tested on its own.
- Add a **Setup** group before the list when the work needs prerequisites (dependency updates, build flags, a "before" measurement), and a **Later (optional)** group for related work that is out of scope.
- Do not give code yet. The user picks the items, usually in order ("let's do the 3").

### 1.3 Measure before changing (when it applies)
For performance work, help the user record a "before" baseline first (e.g. Layout Inspector recomposition counts, a release build, a benchmark), with exact scenarios the user can repeat after each fix. The user runs the measurements and shares the results (often as screenshots); compare against them after each fix.

## 2. Each item: the written tutorial

When the user asks for an item, answer in this format and stop. Do not edit any file yet.

1. **What I will do**: start with the concrete actions, in plain words, before any theory: which files are created, changed, moved or deleted, and what stays untouched. Show a before/after view of the affected files or folders (e.g. a file tree). Say what changes in the build or the app's behaviour, or that nothing does. The user must be able to tell exactly what will happen on disk from this part alone.
2. **The concept**: the idea behind the problem in plain words, with a small example when it helps. Explain the general rule, not only this code. Tie it to concrete situations in this project (e.g. "when upstream releases a fix…") rather than abstract benefits.
3. **The problem in this code**: point at the code by class and method name, never by line number, and show what goes wrong (e.g. what recomposes, what allocates, which bug happens).
4. **The change, step by step**: before/after code for each step, small enough to read. Show every place that changes, including imports and callers.
5. **Why it works**: tie the change back to the concept.
6. **How to verify**: the manual tests and, when it applies, the measurement scenarios with the expected result.

Then wait. The user may ask questions, disagree, or suggest a different solution. Answer the questions; when the user proposes another approach, evaluate it honestly and use it if it works.

Some items end with "keep the code as it is". Say so clearly with the reason; teaching why the current code is right is still a finished item.

## 3. Apply only when the user says so

- Edit the code only after an explicit "apply it" / "you can apply" for that item. Approval for one item never covers the next.
- Re-read the current file before editing: the user may have committed or changed it since the tutorial. Apply the tutorial's change to the code as it is now.
- Build after editing and report the result honestly, including warnings that matter. Say plainly that you built it but did not run it on a device.
  - Build the module you changed: `./gradlew :processing-android-core:assemble`, `:backend-android-p4:assemble`, `:processing-compose-api:assemble` or `:processing-compose:assemble`.
  - Then always build the sample, because it uses the libraries the way an external user would: `./gradlew :sample:assembleDebug`.
- Summarise what changed, then give the manual tests to run.
- The item is done only when the user says it was tested.

## 4. After every finished item

End the reply with the updated **Remaining tasks** checklist so the user never needs to scroll back: the Setup group, the numbered items (done ones marked, with a one-line result such as a measured gain), and the Later (optional) group.
- Mark an item as "Applied ✅, still to do: your manual test" until the user confirms the test.
- Never include commit steps or commit reminders, except for `:processing-android-core` (see below). The user commits on their own.
- **Core commit warnings:** `CLAUDE.md` requires the unmodified upstream import to be its own commit, and every later change to the core's Java sources or assets to be a small, focused commit prefixed `core:` and logged in `processing-android-core/CORE_CHANGES.md`. So warn the user when a core commit point is reached:
  - before applying a change to the core's Java sources or assets, if earlier core work is still uncommitted (check with `git status`), so the two don't end up in one commit;
  - after a core change is applied and tested, listing the files that belong in that commit, a suggested `core:` message, and the matching `CORE_CHANGES.md` entry.
  Never run the commit yourself.

## 5. Findings outside the scope

Bugs or issues you find that are not part of the current list (e.g. a bug in a ViewModel while refactoring the UI):
- Tell the user, and say whether the finding is verified or only inferred from reading the code. If it is inferred, give the user a way to confirm it.
- Ask whether to fix it now, add it to the list, or record it where the user tracks bugs. Never post anywhere outside the repo without showing the exact text and getting an explicit yes, every time.

## 6. Code rules

- Write code that matches the surrounding code: naming, idioms and comment density.
- Don't write code comments that repeat what the tutorial already explained. Only keep comments that carry information the code and the conversation don't.
- Remove imports that a change leaves unused.
- Point at code by class and method name in all explanations.
