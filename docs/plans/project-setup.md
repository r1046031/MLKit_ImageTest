# Project setup: agent skills, AGENTS.md and Context7 MCP

Set up the agent tooling for the ML Kit GenAI Image Description app (home screen with a round camera button → camera view → description screen). No app code is written in this task.

## Implementation plan

1. [ ] **Git init** — `git init` on the project folder (needed for the committing skill). Asked separately before running.
2. [ ] **Clean code skills** — copy `ub-quality` (with its `references/`) from Biezoender, plus the Kotlin/Android `clean-code` skill from ToDo, into `.agents/skills/`.
3. [ ] **Custom skills** — copy `project-planning` and `committing` from Biezoender into `.agents/skills/` and adapt them:
   - remove the Blazor / `plan-ui-change` references and point to the Android skills instead
   - remove references to `ARCHITECTURE.md` until one exists
4. [ ] **Official Android skills (Google)** — install the same skills the ToDo app uses (`hilt`, `navigation-3`). Check the official Google Android skills repo for Compose/CameraX skills worth adding too, and pin them in `skills-lock.json`.
5. [ ] **AGENTS.md** — based on the Biezoender version, adapted for this project:
   - hard rules: never read `.env`; plan first; commit per change after approval; follow ub-quality and clean-code
   - GitHub: reading is fine, writing needs permission, GitHub issues are not used
   - no YouTrack
   - project context: Kotlin + Jetpack Compose, the 3 screens, ML Kit GenAI Image Description (on-device Gemini Nano, only on supported devices)
   - student/learning context from the ToDo AGENTS.md (explain the *why*)
   - add `CLAUDE.md` containing only `@AGENTS.md` so Claude Code loads it too
6. [ ] **Context7 MCP** — `.mcp.json` (Claude Code) and `.agents/plugins/project-mcp/mcp_config.json` (same layout as Biezoender) that start `@upstash/context7-mcp` through `dotenv-cli`, reading `CONTEXT7_API_KEY` from `.env`.
7. [ ] **.env.example and .gitignore** — `.env.example` with `CONTEXT7_API_KEY=`, and a `.gitignore` that excludes `.env` (plus the standard Android ignores).
8. [ ] **Verify** — check the skill frontmatter, check that `.env` is git-ignored, and check that the Context7 server shows as connected (`/mcp`) once the key is filled in. `.env` itself is never read.

## Constraints and guidance

- Every added file goes through the committing approval gate (one commit per file/change, exact message shown first).
- `.env` is never read, created or modified.
- No GitHub writes and no YouTrack.
- The Android Gradle project itself is not part of this plan unless requested (see open question).

## Open questions

- Create the Android Studio project (Empty Activity, Compose) yourself, or should I scaffold Gradle files here?
- File name: `AGENTS.md` (standard, recommended) or literally `.agents.md`?
- Also include the `grill-me`/`grilling` skills used in both other projects?
