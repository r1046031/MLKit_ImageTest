# AGENTS

## Hard rules

- Never read, search, print, or otherwise access the contents of `.env` files. Never create or modify `.env` files.
- Always use the `grilling` skill when asked a question about this project, or when a request is unclear.
- Before starting a task, check for relevant skills and use the applicable skill before consulting an MCP server. Use an MCP server only when it is relevant and needed for the task.
- Follow the [ub-quality skill](.agents/skills/ub-quality/SKILL.md) and the Kotlin/Android [clean-code skill](.agents/skills/clean-code/SKILL.md) whenever you create, modify, or review code or documentation.
- Unless the user explicitly says not to, use the [project-planning skill](.agents/skills/project-planning/SKILL.md) to make a concise implementation plan and get the user's approval before making changes. Save implementation plans under `docs/plans/` and remove the task's plan after the work is complete, unless the user asks to keep it. Keep a plan-only request's plan as its requested deliverable.
- Follow the [committing skill](.agents/skills/committing/SKILL.md) for every added file, deleted file, or significant change to an existing file. Handle each one separately: briefly tell the user what changed and why, draft a short imperative commit message, and ask for an explicit yes/no commit approval using the available button prompt. Wait for the answer before proceeding. A yes authorizes only that change's commit; stage only that change. A no means do not commit and continue only if the user otherwise wants the task to continue. Ask permission before any other Git command or Git-related action, including staging outside an approved commit, branching, or pushing.
- Never commit before showing the exact proposed commit message to the user and receiving explicit approval.
- Do not perform unrequested actions, create unrequested files, or add features beyond what the user asked for.

## GitHub

- Reading from GitHub is allowed.
- Never write to GitHub (push, create, update, comment on, close, or delete pull requests, branches, files, or any other data) without the user's explicit permission.
- GitHub issues are not used in this project. Do not create or manage issues.

## Student and learning context

- This project is built by a **student** for the **AI Driven Android Development** course. The goal is to learn Android development by working together with AI agents.
- Explain the *why* behind changes: Compose state, lifecycle, CameraX use cases, permission flow, cloud AI consent and error handling, and architectural choices.
- Act as a guide and mentor. Do not make silent edits; point out key concepts, Kotlin idioms, and Android best practices so the student learns while building.

## Project

Bird ID: the user takes or chooses a photo of a bird, and cloud Gemini identifies the species.

- Language: Kotlin
- UI: Jetpack Compose with Material 3, single activity
- Camera: CameraX; gallery through the system Photo Picker (`PickVisualMedia`)
- AI: [Firebase AI Logic](https://firebase.google.com/docs/ai-logic) with the Gemini Developer API backend, called only after the user taps *Identify*
- Build: Gradle with Kotlin DSL and a version catalog (`gradle/libs.versions.toml`). Do not hardcode dependency strings in `build.gradle.kts`.

- Package        : `be.ilonadefevere.mlkittest`
- SDK levels     : minSdk 29, targetSdk 37, compileSdk 37
- Gradle project : `MLKitTest/` (single `app` module)

### Repository structure

```
MLKitTest/app/src/main/java/be/ilonadefevere/mlkittest/
  MainActivity.kt                      edge-to-edge activity hosting AppNavigation
  data/BirdIdentificationRepository.kt Firebase AI Logic: bird-expert prompt, streams Gemini's answer
  data/PhotoStorage.kt                 cacheDir/photos/ files: new camera file, copy of a picked image, decoding
  ui/navigation/                       Routes.kt, AppNavigation.kt (Navigation 3 keys and NavDisplay)
  ui/home/                             HomeScreen.kt (round camera button, Choose image)
  ui/camera/                           CameraScreen.kt, CameraPermission.kt (CameraX and CAMERA permission)
  ui/description/                      DescriptionScreen.kt, DescriptionViewModel.kt, DescriptionUiState.kt
  ui/theme/                            Material 3 theme
```

Captured and picked photos are saved to `cacheDir/photos/`; only the file path travels on the back stack.

### Screens

| Screen | Purpose |
|---|---|
| Home | Round camera button that opens the camera, and *Choose image* that opens the Photo Picker. |
| Camera | Live CameraX preview; captures a photo. Requests the `CAMERA` permission first. |
| Description | Shows the photo and *"Identify bird (sends photo to Google)"*, then streams Gemini's answer: species, confidence, evidence and similar species. |

### Bird identification notes

- The photo is uploaded only after the user taps *"Identify bird (sends photo to Google)"*. The tap is the consent for that one photo; never upload a photo without it.
- The prompt in `BirdIdentificationRepository` asks for a fixed plain-text layout and forbids guessing: when unsure, Gemini names the bird group, and it says when no bird is in the photo.
- Failures map to an `ErrorReason` (no internet, configuration, quota, empty answer, unknown) with its own message and *Try again*.

### Firebase AI Logic notes

- Model: `gemini-4-hydrogen`, a stable free-tier model. Check the [models page](https://firebase.google.com/docs/ai-logic/models) before changing it.
- Setup: each developer adds their own Firebase project's `google-services.json` to `MLKitTest/app/`. The file is git-ignored; never commit it.
- App Check is enforced for AI Logic. `MainActivity` installs the **debug** provider, so register the debug secret from Logcat (`DebugAppCheckProvider`) in the Firebase console under App Check → Manage debug tokens.
- Known risk: release builds also use the debug provider. Before any release, install it only in debug builds and use Play Integrity for release.

## Skills

Agent skills live in `.agents/skills`. Skills installed from GitHub are pinned in `skills-lock.json`.

| Skill | Use for |
|---|---|
| `project-planning` | Plans before changes |
| `committing` | Approval-gated commit per change |
| `ub-quality`, `clean-code` | Code and documentation quality |
| `grill-me`, `grilling` | Clarifying unclear requests and stress-testing plans |
| `camerax` | Camera preview and capture |
| `navigation-3` | Navigation between the three screens |
| `android-permissions-security` | The `CAMERA` runtime permission |
| `edge-to-edge` | Window insets and edge-to-edge layout |
| `hilt` | Dependency injection, if the project adopts it |

## MCP server

- Context7 (`@upstash/context7-mcp`) provides current library documentation. It is configured in `.mcp.json` (Claude Code) and `.agents/plugins/project-mcp/mcp_config.json`.
- It runs without an API key (anonymous access with lower rate limits).

## Build and verify

Run from `MLKitTest/`:

```bash
./gradlew assembleDebug
./gradlew test
```

After editing code or build scripts, verify that the project builds.

The Gradle daemon runs on JetBrains JDK 25 (`gradle/gradle-daemon-jvm.properties`). GraalVM's `jlink` fails on Android's system modules, so don't switch the daemon to GraalVM. Each machine points Gradle at its JDK with `org.gradle.java.installations.paths` in the user-level `~/.gradle/gradle.properties`, for example Android Studio's `jbr` folder.
