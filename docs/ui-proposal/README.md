# Queens Gallery: new UI proposal and build plan

Written 29 Nov 2026. This is the second version of the proposal: the user chose the "Night gallery" direction and asked for a day and a night mode, good loading states, and a site that works on slow phones with poor internet. The first version (a lighter "gallery wall") is in git history only. `docs/design/` is older still; do not use it.

**Goal:** restyle the whole `web/` app so it looks and moves like the mock-up in `mock/`, in both modes, with no change to what the app does beyond the additions this plan lists.

**Who builds it:** Sonnet agents implement one task at a time. An Opus agent reviews at every gate and builds the three tasks marked (Opus). Nobody improvises the design: the mock-up is the answer.

## What is in this folder

| File | What it is | Who reads it |
| --- | --- | --- |
| `HANDOFF.md` | How to run the build: state, order, who builds what, prompts for the builder and reviewer agents. | Whoever starts the agents |
| `mock/index.html` | The approved look, as a working page. Five screens behind the tabs at the top. | Everyone, first |
| `mock/src/styles.css`, `body.html`, `app.js` | The mock-up's source. **The source of truth for every colour, size, radius, shadow and timing.** | Implementers copy from it |
| `mock/build.py` | Rebuilds `mock/index.html` and `mock/artifact.html` from `mock/src/`. | Only if the mock-up changes |
| `01-design-spec.md` | The design in words: idea, ease of use, the two modes, components, motion, loading states, speed budget, copy. | Everyone, second |
| `02-plan-foundation.md` | Stage 1: fonts, tokens, modes, effect levels, shared pieces, loading seam, review tools. | Implementer, reviewer |
| `03-plan-shop.md` | Stage 2: the shop page and the cart. | Implementer, reviewer |
| `04-plan-checkout-confirmation.md` | Stage 3: checkout and the confirmation page. | Implementer, reviewer |
| `05-plan-admin.md` | Stage 4: the owner's pages. | Implementer, reviewer |
| `06-plan-polish-signoff.md` | Stage 5: motion audit, slow-phone pass, accessibility, clean-up, docs, final review. | Implementer, reviewer |
| `review-gates.md` | What the reviewer checks at each gate, and what counts as a fail. | Reviewer |

The client's copy of the mock-up is published at https://claude.ai/artifact/PLLX74P2zrY9zAj72ydGhE (private until the account owner shares it).

## How to view the mock-up

```bash
cd docs/ui-proposal/mock && python3 -m http.server 5198
# then open http://localhost:5198/index.html
```

Tabs: Shop (`#shop`), Checkout (`#checkout`), Order confirmed (`#confirmed`), Your orders page (`#orders`), How it works (`#how`).

Look at every tab **four ways**: 390px and 1440px wide, night and day (the round lamp button in the header switches). Then:

- Move the mouse over the top of the shop, and scroll slowly from the top to the size picker (1440 wide).
- Click the size picker, "Add to cart", the cart, "See all 16 items", the gift and delivery switches; type a card message; empty the name field and press "Pay".
- Press **Slow connection** (top right) on every tab: that is the loading state of that screen.
- On "How it works", press **Lighter version** and go back to the shop: that is what a slow phone gets.

## Rules for every task (read before any code)

0. **Ease of use comes first** (user, 29 Nov 2026, repeated when choosing this direction). Where beauty and ease pull apart, ease wins: nothing a shopper needs is hidden behind an animation, a hover or a scroll effect; every tap answers at once; every touch target is at least 44px; inputs are at least 16px text. The full list is section 2 of the spec, and every gate checks it.
1. **The cake never covers words** (user, 29 Nov 2026). At every width, in every scroll position, no part of a cake image may overlap a heading, paragraph, price, label or button. The layout guarantees this (section 6 of the spec); do not "improve" the layout in a way that breaks it. Gate 2 measures it.
2. **The mock-up wins on looks; the plan wins on words and behaviour.** If the plan and `mock/src/` disagree on a visual value, `mock/src/` is right. For text, the copy deck in the spec is right, and text the spec does not list stays as it is in the app today. An explicit instruction in a task that differs from the mock (a rule written out in the task, a class it renames, a thing it says to leave out) is an allowed difference: the task is right. If something is in neither, stop and ask; do not invent.
3. **No behaviour changes except the listed additions.** Every existing feature, validation rule, message, route, storage key and aria attribute stays. The additions are listed under "Additions" below. Anything else is out of scope.
4. **Do not touch** `web/src/store.tsx`, `data.ts`, `geo.ts`, `phone.ts`, `format.ts`, the non-JSX code of `Checkout.tsx` (state, validation, submit) apart from its import lines (the map import Task 1.7 changes, and new imports the Stage 3 tasks need), `GoogleMap.tsx` and `OsmMap.tsx` beyond the colour values named in Stage 3, or anything under `api/`.
5. **Copy CSS, don't rewrite it.** Port rules from `mock/src/styles.css` with their values unchanged. Rename a class only where a task says so.
6. **Every colour comes from a token.** Components never contain a colour literal, except the fixed "physical" things the mock paints the same in both modes (the paper card and placard, the lavender bulk band, the status pills, the seal, the brass picture light, the map). If you type a hex code or `rgba(` outside `tokens.css`, check that the mock has that exact literal on that exact rule.
7. **Both modes, every time.** A task is not done until its screen has been looked at in night and in day. The reviewer fails a gate for a screen that was only checked in one.
8. **Full and lite, every time.** Anything that moves by itself, follows the pointer, or uses a canvas exists only at effect level `full`. At `lite` the same screen must look finished and complete with nothing running. Section 8 of the spec.
9. **Plain CSS in `web/src/styles/`**, no CSS framework, no CSS-in-JS, no animation library. The only new packages are the ones Stage 1 names.
10. **Raffin has one weight (400).** Never set `font-weight` above 400 on Raffin text, and keep `font-synthesis: none`. Raffin and Aileron have no ₦ and no ″ glyph: see "Naira and inch marks" in the spec.
11. **Effects use a block body.** `useEffect(() => { … })`, never an expression body that returns a value (newer Chrome returns a promise from `window.scrollTo`).
12. **Animate `transform` and `opacity` only.** Never animate or set per frame: `width`, `height`, `top`, `left`, `margin`, `box-shadow`, `filter`, `background-position` on a large element. No `backdrop-filter` and no `mix-blend-mode` anywhere. The only exceptions are the ones already in the mock, all small or one-off: the `grid-template-rows` open/close; the headline's light on pointer devices at `full`; the header's colour change when it sticks; the dimension line's width; hover and focus `box-shadow` on buttons, size chips and inputs; the one-time `filter: brightness()` on the cake during the lights-on intro; the placeholder shimmer. Do not add to this list.
13. **One task, one commit** (plus separate commits for fixes after a gate). Run `npm run build` in `web/` before each commit; it must pass with no TypeScript errors. Commit messages are short and plain, in the style of `git log`.
14. **Stop at each gate.** A stage is not finished until its gate in `review-gates.md` passes. Do not start the next stage first.
15. **Writing style in user-facing text:** sentence case, no "A · B · C" strings, no em dashes, and none of the characters `✓ → ← ↗` anywhere, typed or as entities (`&rarr;`, `&larr;`, `&#8599;`, `&#10003;`; today's code has several). The fonts do not have them: use the `<Tick/>` icon, and drop arrows. Use the copy in the spec word for word. Plain words: it is "Add to cart", never "Acquire"; the gallery idea is visual, plus the three small eyebrow lines the spec lists.
16. **Old CSS is deleted task by task.** Read "How old and new CSS live together" in `02-plan-foundation.md` before Stage 1. Skipping the "Delete the old rules" step is the most likely way to fail a gate.

## Additions (the only new behaviour)

1. Day and night modes with a lamp button; first visit follows the device; the choice is remembered (`localStorage` key `qg.mode`).
2. Effect levels `full` and `lite`, chosen automatically (spec section 8).
3. Photos fade in over a placeholder; a photo that fails shows the brand placeholder.
4. Loading states: skeletons behind one seam (`useReady`), a loading state for the map, busy states on buttons that already wait (spec section 9).
5. The admin pages and the map load as separate chunks, so shoppers do not download them with the shop.
6. An "offline" notice.
7. On phones, a bar with the total and a Pay button stays at the bottom of checkout.
8. New shop sections: steps ribbon, bulk band, gift section, year-round section, Find us (content from the first version of this plan, already agreed).
9. The cake's size picker starts on the highest-priced size.

## Order of work

| Stage | File | Tasks | Gate |
| --- | --- | --- | --- |
| 1 Foundation | `02-plan-foundation.md` | 1.1 to 1.8 | Gate 1 |
| 2 Shop and cart | `03-plan-shop.md` | 2.1 to 2.10 | Gate 2 |
| 3 Checkout and confirmation | `04-plan-checkout-confirmation.md` | 3.1 to 3.5 | Gate 3 |
| 4 Admin | `05-plan-admin.md` | 4.1 to 4.4 | Gate 4 |
| 5 Polish and sign-off | `06-plan-polish-signoff.md` | 5.1 to 5.6 | Final gate |

Stages run in order. Inside a stage, tasks run in order (later ones use earlier ones). Work on a branch named `brand-ui`.

**Allowed differences from the mock (the only ones):**

- The mock's dark tab bar, its "Slow connection" button and its "How it works" tab are preview tools, not part of the site.
- The app keeps its demo banner above the season bar, and the season bar and footer on checkout and confirmation.
- The cart button stays in the checkout header.
- The real map replaces the mock's drawn one, and stays light in both modes.
- Checkout panels are `<fieldset>`s. Closed gift and delivery fields are removed from the page, not hidden.
- "Pay" opens today's demo payment step at once; the busy state the mock shows on "Pay" appears on that step's confirm button instead.
- The lights-on intro plays once per browser session, not on every load.
- Page changes use a simple fade, not the mock's tab transition.
- The app has screens the mock does not draw (order detail as its own page, Products, Settings, sign-in, "order not found", the out-of-range state): they are built from the mock's parts by the rules in their tasks.
- Generated text follows the data (dates read as `longDate` prints them, for example "Sun, 20 Dec"; option names and prices come from the store). Strings the spec does not list keep today's wording.

## Suggested model use

- **Sonnet:** every implementation task not marked (Opus). Give it this README, `01-design-spec.md`, the one stage file, and tell it which task.
- **Opus:** every gate (it reads `review-gates.md`, runs the tools, compares with the mock-up, and writes a pass or a fix list), plus tasks **1.3** (modes and effect levels), **2.3** (the room: lamp, travelling cake, dust) and **5.1** (motion audit). Those three carry the logic that is easiest to get subtly wrong.

## Decisions already made (do not reopen)

- Direction: Night gallery (user, 29 Nov 2026), with a day mode of equal quality.
- First visit follows the device's light or dark setting. One constant (`DEFAULT_MODE` in the boot script in `web/index.html`) can force night for everyone if the owner prefers; leave it `null`.
- Brand first, Christmas as a removable season layer ("the current exhibition").
- Headings in Raffin from `web/src/assets/fonts/`. The commercial licence is still to be bought; that is the user's job, not the builder's.
- Product photos are Unsplash stand-ins for now, in `web/src/assets/photos/`. The owner's own uploads replace them through the admin.
- No service worker in this build (see open items).

## Open items for the user (not blockers for the build)

1. **Raffin licence.** The file in the repo is the foundry's file; a desktop/web licence (about $21, Roomspace Creative Lab or MyFonts) must be bought before the site goes public.
2. **Real photos before real payments.** The stand-in cake is topped with nuts; hers has candied fruit, orange slices and cashews. Recommend the shop does not take live payments until her own photos are up. The photo guide for her is in the spec (section 7): the cake must be shot from directly above for the round frame to work.
3. **The cake turning as you scroll** only happens for the stand-in photo, which is known to be a top-down shot. Her uploads sit still (they still tilt, catch the light and travel). A one-tick "taken from above" box in the product editor would switch turning on for her photos; it needs a new product field, so it is left as a follow-up.
4. **"In the kitchen all year" section.** Its three categories come from her brand deck. Confirm with her that she wants it, and the wording, before launch. It is behind one flag (`SHOW_YEAR_ROUND` in `web/src/season.ts`).
5. **Unsplash credit.** If the stand-ins go live, keep the credit line in the footer (Unsplash asks for it).
6. **Offline use.** The site shows a notice when the phone is offline and keeps the cart. Making the shop open with no connection at all needs a service worker; that is a follow-up, best done after the API is connected.
