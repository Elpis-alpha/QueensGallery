# Handoff: building the Night gallery UI

For whoever starts the build agents. Everything they need is in this folder; this page says how to run them.

## State on 29 Nov 2026

- **Done:** the mock-up (`mock/`, published at https://claude.ai/artifact/PLLX74P2zrY9zAj72ydGhE), the design spec, five stage plans and the review gates. The plan was reviewed once by a separate agent and corrected.
- **Not done:** nothing in `web/` is built. The only files added there are fonts and brand assets (`web/src/assets/fonts/`, `web/src/assets/brand/`).
- **Not tested:** the plan's code snippets were read and reviewed, not run. The review scripts (`npm run shots`, `npm run perf`) do not exist yet; Task 1.8 writes them.

## Before starting

1. Open the mock-up in night and day, at phone and desktop width, and press "Slow connection" on each tab (`README.md` says how to serve it locally).
2. Create the branch: `git checkout -b brand-ui` from `main`.
3. In `web/`: `npm install`. For the map on checkout, `web/.env.local` needs the Google Maps key (see the root `CLAUDE.md`); without it the map falls back to OpenStreetMap, which is fine for the build.

## How to run it

One task at a time, in order, one commit per task. A stage ends at its gate; the next stage does not start until the reviewer writes PASS.

| Stage | File | Builder | Gate |
| --- | --- | --- | --- |
| 1 Foundation | `02-plan-foundation.md` | Sonnet; **Opus for Task 1.3** | Gate 1 |
| 2 Shop and cart | `03-plan-shop.md` | Sonnet; **Opus for Task 2.3** | Gate 2 |
| 3 Checkout and confirmation | `04-plan-checkout-confirmation.md` | Sonnet | Gate 3 |
| 4 Admin | `05-plan-admin.md` | Sonnet | Gate 4 |
| 5 Polish and sign-off | `06-plan-polish-signoff.md` | Sonnet; **Opus for Task 5.1** | Final gate |

### Prompt for a builder

> You are implementing one task of a UI rebuild. Read `docs/ui-proposal/README.md` and `docs/ui-proposal/01-design-spec.md` in full, then `docs/ui-proposal/<stage file>`. Do **Task <n.n>** only, exactly as written, on branch `brand-ui`. The mock-up in `docs/ui-proposal/mock/src/` is the source for every visual value: copy its CSS, do not rewrite it. Check your work in night and day modes at 390 and 1440 wide. Run `npm run build` in `web/` before committing. If the plan is unclear, contradicts the code, or cannot be followed, stop and report; do not improvise. Finish with: what you changed, what you checked and how, and anything you could not check.

### Prompt for the reviewer

> You are the reviewer for Gate <n> of a UI rebuild. Read `docs/ui-proposal/README.md`, `01-design-spec.md`, `<stage file>` and `review-gates.md`. Follow "How to review, every gate", then "Always check", then the Gate <n> list. Run every check yourself by script and paste the output; a check you could not perform is "not checked", never passed. Compare the app with the mock-up in night and day at 390 and 1440. Write findings as Blocker, Fix or Note with file and line or screen, width and mode. End with PASS or FAIL. Do not fix anything yourself.

After a FAIL, give the findings to a builder as its task ("fix these findings from Gate n; one commit; do not change anything else"), then run the gate again from the start.

## What matters most (the user's words, in order)

1. Ease of use for shoppers comes before any effect.
2. The cake never covers text.
3. Both light and dark modes, each finished.
4. Usable on slow devices with poor internet; good loading states.
5. Good animations and transitions, where the device can afford them.

Each is a rule in `README.md` and a measured check in `review-gates.md`.

## Where agents are most likely to go wrong

- **Skipping "Delete the old rules"** at the end of a task. Old CSS leaks through and the gate fails (README rule 16).
- **Checking one mode only.** A colour typed as a literal instead of a token is right in one mode and wrong in the other (rules 6 and 7).
- **Task 2.3, the room.** React owns every class name; the room's code may only set inline styles, and must cope with missing elements. The gate tests a size change after scrolling, which is where this shows.
- **`Checkout.tsx`.** Only JSX and import lines change. The state, validation and submit code stay as they are.
- **Claiming a check passed.** The reviewer's scripts decide, not the commit message.

## Open items for the user

These do not block the build; the full list is at the end of `README.md`.

- Buy the Raffin licence before the site is public.
- The owner's photos, taken from directly above, before real payments.
- Whether first visits follow the device (as planned) or always open in night mode.
- The owner's yes on the "In the kitchen all year" section.
