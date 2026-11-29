# Queens Gallery: new UI proposal and build plan

Written 29 Nov 2026. This folder replaces the earlier visual review in `docs/design/` (made before the owner's brand deck arrived; do not use it).

**Goal:** restyle the whole `web/` app in the owner's brand so that it looks like the mock-up in `mock/`, with no change to what the app does.

**Who builds it:** Sonnet agents implement one task at a time. An Opus agent reviews at every gate. Nobody improvises the design: the mock-up is the answer.

## What is in this folder

| File | What it is | Who reads it |
| --- | --- | --- |
| `mock/index.html` | The approved look, as a working page. Open it in a browser. Five screens behind the tabs at the top. | Everyone, first |
| `mock/src/styles.css`, `body.html`, `app.js` | The mock-up's source. **The source of truth for every colour, size, radius, shadow and timing.** | Implementers copy from it |
| `mock/build.py` | Rebuilds `mock/index.html` and `mock/artifact.html` from `mock/src/`. | Only if the mock-up changes |
| `01-design-spec.md` | The design in words: concept, tokens, components, motion table, copy, rules. | Everyone, second |
| `02-plan-foundation.md` | Stage 1: fonts, tokens, brand assets, shared pieces, screenshot tool. | Implementer, reviewer |
| `03-plan-shop.md` | Stage 2: the shop page and the cart. | Implementer, reviewer |
| `04-plan-checkout-confirmation.md` | Stage 3: checkout and the confirmation page. | Implementer, reviewer |
| `05-plan-admin.md` | Stage 4: the owner's pages. | Implementer, reviewer |
| `06-plan-polish-signoff.md` | Stage 5: motion pass, accessibility, clean-up, docs, final review. | Implementer, reviewer |
| `review-gates.md` | What the reviewer checks at each gate, and what counts as a fail. | Reviewer |

The client's copy of the mock-up is published at https://claude.ai/artifact/PLLX74P2zrY9zAj72ydGhE (private until the account owner shares it).

## How to view the mock-up

```bash
cd docs/ui-proposal/mock && python3 -m http.server 5198
# then open http://localhost:5198/index.html
```

Tabs: Shop (`#shop`), Checkout (`#checkout`), Order confirmed (`#confirmed`), Your orders page (`#orders`), Building blocks (`#blocks`). Look at each at 390px and at 1360px wide. Click things: size picker, "Add to cart", the cart, "See all 16 items", the gift and delivery switches, typing a card message, "Pay".

## Rules for every task (read before any code)

0. **Ease of use comes first** (user, 29 Nov 2026). Where beauty and ease pull apart, ease wins: nothing a shopper needs is hidden behind an animation, a hover or a scroll effect; every tap answers at once; every touch target is at least 44px; inputs are at least 16px text; the page is usable on a cheap Android phone on a slow connection. The full list is "Ease of use" in the spec, and every gate checks it.
1. **The mock-up wins on looks; the plan wins on words and behaviour.** If the plan and `mock/src/` disagree on a visual value, `mock/src/` is right. For text, the copy deck in the spec is right, and text the spec does not list stays as it is in the app today. Where a task says "allowed difference", the task is right. If something is in neither, stop and ask; do not invent.
2. **No behaviour changes.** Every existing feature, validation rule, message, route, storage key and aria attribute stays. The plan lists the few additions (new shop sections, motion, a live card preview). Anything else is out of scope.
3. **Do not touch** `web/src/store.tsx`, `data.ts`, `geo.ts`, `phone.ts`, `format.ts`, the non-JSX code of `Checkout.tsx` (state, validation, submit), `GoogleMap.tsx` and `OsmMap.tsx` beyond the colour values named in Stage 3, or anything under `api/`.
4. **Copy CSS, don't rewrite it.** Port rules from `mock/src/styles.css` with their values unchanged. Rename a class only where a task says so.
5. **Plain CSS in `web/src/styles/`**, no CSS framework, no CSS-in-JS, no animation library. The only new packages are the ones Stage 1 names.
6. **Raffin has one weight (400).** Never set `font-weight` above 400 on Raffin text, and keep `font-synthesis: none`. Raffin and Aileron have no ₦ and no ″ glyph: see "Naira and inch marks" in the spec.
7. **Effects use a block body.** `useEffect(() => { … })`, never an expression body that returns a value (newer Chrome returns a promise from `window.scrollTo`).
8. **Reduced motion.** Every animation must be off under `prefers-reduced-motion: reduce`. The global rule in the stylesheet does most of it; JS-driven motion must check too.
9. **One task, one commit** (plus separate commits for fixes after a gate). Run `npm run build` in `web/` before each commit; it must pass with no TypeScript errors. Commit messages are short and plain, in the style of `git log`.
10. **Stop at each gate.** A stage is not finished until its gate in `review-gates.md` passes. Do not start the next stage first.
11. **Writing style in user-facing text:** sentence case, no ALL CAPS labels, no "A · B · C" strings, no em dashes, and none of the characters `✓ → ← ↗` anywhere (the fonts do not have them: use the `<Tick/>` icon, and drop arrows). Use the copy in the spec word for word.
12. **Old CSS is deleted task by task.** Read "How old and new CSS live together" in `02-plan-foundation.md` before Stage 1. Skipping the "Delete the old rules" step is the most likely way to fail a gate.

## Order of work

| Stage | File | Tasks | Gate |
| --- | --- | --- | --- |
| 1 Foundation | `02-plan-foundation.md` | 1.1 to 1.6 | Gate 1 |
| 2 Shop and cart | `03-plan-shop.md` | 2.1 to 2.9 | Gate 2 |
| 3 Checkout and confirmation | `04-plan-checkout-confirmation.md` | 3.1 to 3.5 | Gate 3 |
| 4 Admin | `05-plan-admin.md` | 4.1 to 4.4 | Gate 4 |
| 5 Polish and sign-off | `06-plan-polish-signoff.md` | 5.1 to 5.6 | Final gate |

Allowed differences from the mock (the only ones): the cart button stays on the checkout header; the demo banner, season bar and footer show on checkout and confirmation; the real map replaces the mock's drawn one; checkout panels are `<fieldset>`s; the page-change animation is a simple fade and rise; the price does not roll out, only in; closed gift and delivery fields are removed from the page, not hidden; generated text follows the data (the hero label lists real option names, dates read as `longDate` prints them, for example "Sun, 20 Dec"); strings the spec does not list keep today's wording (for example the cart's delivery note).

Stages run in order. Inside a stage, tasks run in order (later ones use earlier ones). Work on a branch named `brand-ui`.

## Suggested model use

- **Sonnet:** every implementation task. Give it this README, `01-design-spec.md`, the one stage file, and tell it which task.
- **Opus:** every gate (it reads `review-gates.md`, takes screenshots, compares with the mock-up, and writes a pass or a fix list), plus tasks 2.2, 2.4 and 5.1, which carry the trickiest motion.

## Decisions already made (do not reopen)

- Brand first, Christmas as a removable season layer (user, 29 Nov 2026).
- Headings in Raffin from `web/src/assets/fonts/`. The commercial licence is still to be bought; that is the user's job, not the builder's.
- Product photos are Unsplash stand-ins for now, kept in `web/src/assets/photos/`. The owner's own uploads replace them through the admin.
- Single light theme. No dark mode.

## Open items for the user (not blockers for the build)

1. **Raffin licence.** The file in the repo is the foundry's file; a desktop/web licence (about $21, Roomspace Creative Lab or MyFonts) must be bought before the site goes public.
2. **Real photos before real payments.** The stand-in cake is topped with nuts; hers has candied fruit, orange slices and cashews. Recommend the shop does not take live payments until her own photos are up, or the stand-ins are captioned. A photo guide for her is in the spec.
3. **"In the kitchen all year" section.** Its three categories come from her brand deck. Confirm with her that she wants it, and the wording, before launch. It is behind one flag (`SHOW_YEAR_ROUND` in `web/src/season.ts`).
4. **Unsplash credit.** If the stand-ins go live, keep the credit line in the footer (Unsplash asks for it).
