# Pixel Controls

Google Pixel–style (Android 17) volume panel and control center for the **Xiaomi Pad 8 Pro** (HyperOS 4, Android 17), no root required.

## How it works (in short)
An AccessibilityService intercepts the volume keys and the swipe from the top edge, and shows its own panels in overlay windows. The original HyperOS panels stay in the system, covered by ours. System toggles (Wi-Fi, Bluetooth, airplane mode) go through Shizuku.

## Project documentation
The originals live in the Claude Project "PIXEL CONTROLS"; `docs/` is a copy synced at every checkpoint. Project documents are written in Italian.

| File | Contents |
|---|---|
| `docs/STATE.md` | Where we are: next step, blockers, session log |
| `docs/PLAN.md` | Phase plan and checklist, risks, milestones |
| `docs/WORKFLOW.md` | Working rules with Claude (checkpoints, context limit, commands, commit conventions) |
| `docs/DECISIONS.md` | Decision log |
| `docs/BACKLOG.md` | Bugs and improvements |
| `docs/PROMPT_RIPRESA.md` | Prompt to paste at the start of every new chat in the Project |
| `docs/ISTRUZIONI_PROGETTO.md` | Text of the Claude Project instructions |
| `docs/fase-N-*/` | Brainstorming, engineering, design and tests for each phase |

## Phases
0. Tooling and project setup
1. Volume panel
2. Control center

## Conventions
- Commits follow [Conventional Commits](https://www.conventionalcommits.org/) in English, one commit per plan step, with a `Refs: <step ID>` trailer.
- Code comments and this README are in English.
