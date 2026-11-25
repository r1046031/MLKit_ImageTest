---
name: project-planning
description: Create concise, actionable implementation plans for this repository and guide approval-gated work. USE FOR: when asked to make a plan, or before implementing a requested change under AGENTS.md. DO NOT USE FOR: domain-specific how-to guidance owned by an Android skill (camerax, navigation-3, edge-to-edge, android-permissions-security, hilt); consult those skills while planning instead.
---

# Project Planning

Create a short, repository-aware plan that makes the intended work, constraints, approval gate, and verification clear. Use this skill for explicit planning requests and for the plan required before implementing a change in this repository.

## When to Use

- The user asks for an implementation plan.
- A requested change requires a plan and approval under `AGENTS.md`.

## When Not to Use

- The user asks a straightforward project question that does not request planning or changes.

## Workflow

1. **Check applicable guidance.** Read relevant repository files and check available skills first, especially the Android skills (`camerax`, `navigation-3`, `edge-to-edge`, `android-permissions-security`, `hilt`) when the task touches their area. Use an applicable skill before consulting an MCP server; consult a configured MCP server (Context7) only when relevant and needed. Keep research proportional to the task.
2. **Write a concise plan.** Unless the user explicitly opts out, use Markdown with a title, numbered actionable steps, and `[ ]` status markers. Include constraints, dependencies, and verification. For implementation work, keep steps small enough to report progress accurately.
3. **Include project guidance.** State that the best practices in `AGENTS.md` apply, and name the Android skills that the plan relies on. Keep MCP lookups targeted and do not expose credentials or unrelated source.
4. **Save and request approval.** Always save the plan under `docs/plans/` with a descriptive filename, including plan-only requests. Present the saved plan and wait for approval before changing implementation files. If the user asked only for a plan, stop after presenting it and keep the saved plan as the deliverable. If the user opted out of planning, do not create a plan.
5. **Execute approved work.** Follow the approved steps, update checkboxes as each step completes, and report changes and verification truthfully. After any completed step that adds or removes a file, or makes substantial edits to a file, follow the [committing skill](../committing/SKILL.md). Once implementation work is complete, remove its plan file unless the user asked to keep it. Do not mark a step complete if it failed or remains unverified.

## Plan Format

```markdown
# <Short task title>

## Implementation plan

1. [ ] **<Action>** — <brief description and outcome>
2. [ ] **Verify** — <specific validation, e.g. `./gradlew assembleDebug`>

## Constraints and guidance

- Follow the best practices and guidelines in `AGENTS.md`.
- Use the relevant Android skills and the Context7 MCP server as applicable.
- <Task-specific constraints, tests, and dependencies>
```

## Validation

- [ ] The plan is always saved under `docs/plans/` and contains clear, ordered actions.
- [ ] Project constraints, relevant skills/MCP use, and specific verification are stated.
- [ ] Approval is obtained before implementation changes.
- [ ] Progress markers and verification results reflect what actually completed.

## Common Pitfalls

| Pitfall | Solution |
|---|---|
| Starting implementation after presenting a plan but before approval | Stop and wait for explicit user approval. |
| Using generic steps that do not identify project constraints | Inspect the relevant code and state applicable Android, testing, and dependency requirements. |
| Treating a plan-only request as permission to implement | Present and save the plan, then stop. |
| Marking validation complete after a failed or unavailable check | Report the failure or limitation accurately and leave the step incomplete. |
| Assuming ML Kit GenAI works everywhere | Plan for the feature-availability check; Gemini Nano runs only on supported devices. |
| Calling an MCP server to satisfy a checklist | Use Context7 only when current library docs are needed; state when no lookup is needed. |
