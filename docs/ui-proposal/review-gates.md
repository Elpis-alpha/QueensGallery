# Review gates

For the reviewing agent (Opus). One gate per stage. The implementer must not start the next stage until you write **PASS**.

## How to review, every gate

1. Read `README.md` (the rules) and `01-design-spec.md`. Read the stage file you are gating.
2. Read the diff for the stage: `git log --oneline main..brand-ui` and `git diff <first commit of the stage>^..HEAD -- web/`.
3. Start the app (`cd web && npm run dev`) and the mock (`cd docs/ui-proposal/mock && python3 -m http.server 5198`). Run `npm run shots`, `npm run shots -- --slow` and `npm run shots -- --mock` in `web/`. Look at the PNGs in `web/.shots/`: each app screen next to its mock screen, **at 390 and 1440, in night and in day**. Four comparisons per screen.
4. Then use the app by hand in a browser at 390 wide for the stage's flows, once in each mode. Screenshots are taken at the lite effect level and show no motion or behaviour: anything that moves must be watched live at `?fx=full`.
5. Write your verdict as a list. Each finding has: where (file and line, or screen, width and mode), what is wrong, what the mock or spec says, and a severity:
   - **Blocker:** breaks a rule in the README, a behaviour, an ease-of-use rule, a speed budget, or is visibly different from the mock in layout, colour, type or copy in either mode.
   - **Fix:** small visual difference (a few pixels of spacing, a slightly different shadow).
   - **Note:** an observation, no action needed.
   The gate passes when there are no Blockers and no Fixes left. Notes do not block.
6. If the implementer says the plan is wrong or impossible somewhere, do not let them improvise: decide from the mock, record the decision at the bottom of the stage file under a heading "Decisions at the gate", and carry on. If you cannot decide from the mock and spec, stop and ask the user.

Do not pass a gate on the implementer's word. "I verified" in a commit message is a claim; run the check.

**You have no DevTools window. Do every "DevTools" check by script** and paste what it printed into your verdict: Playwright gives you `page.emulateMedia` (colour scheme, reduced motion), a CDP session for network and CPU throttling (as `perf.mjs` does), request blocking with `page.route`, `getComputedStyle` for which rule won and for colours (compute contrast from the two computed colours), `getBoundingClientRect` for sizes, and video or a burst of screenshots for anything you must watch. A check you could not actually perform is reported as "not checked", never as passed.

Pages a stage has not restyled yet are only expected to work in day mode; use day when a test sends you to one.

## Always check (every gate)

- [ ] `npm run build` passes with no TypeScript errors or warnings about unresolved assets.
- [ ] `npm run shots` exits 0 (with `--no-targets` at Gate 1 only): overflow 0 for every page in both modes, both `boot` lines correct, no console errors, and from Gate 2 on every `cake overlap` line is 0, the `fold` check passes and no touch target under 44px is listed for a page a finished stage owns. `npm run shots -- --slow` prints every `shift` at 0.05 or less for those pages.
- [ ] **Both modes.** Every screen this stage restyled is correct in night and in day. Look for: text that vanished (same colour as its ground), a white or black box that ignored the mode, a border that disappeared, an icon stuck in one colour.
- [ ] Rule 3: no behaviour changed beyond the README's "Additions". Spot-check by reading the diff of any file under "Do not touch" (rule 4): it should be empty or exactly what the plan allowed.
- [ ] Rule 6: `grep -nE "#[0-9a-fA-F]{3,8}\b|rgba?\(" web/src/styles/*.css | grep -v tokens.css`. Every literal this stage added exists in `mock/src/styles.css` on the same rule (or is one the stage file wrote out). Anything else is a Blocker: it will be wrong in one of the modes.
- [ ] Rules 10 and 15: search the diff for `font-weight` on headings and prices (must be 400 or absent) and for the characters `✓ → ← ↗` in `.tsx` files (must be none).
- [ ] Rule 12: search the stage's CSS for `backdrop-filter` and `mix-blend-mode` (none), and for `transition` or `@keyframes` that touch `width`, `height`, `top`, `left`, `margin` or `box-shadow` on anything larger than a button (none beyond the exceptions README rule 12 lists, each of which is in the mock).
- [ ] Rule 16: in DevTools, inspect three restyled elements from this stage (pick the ones most changed). No declaration from `@layer legacy` is applied to them. Then `grep` `styles.css` for two class names this stage took over: no rules left.
- [ ] No new package beyond the three in Task 1.1.
- [ ] Ease of use: at 390×844, can you do the stage's main job with one thumb, without waiting for any animation, and without guessing what anything does?

## Gate 1: Foundation

- [ ] Fonts: headings are Raffin, text is Aileron, both load from the bundle (Network tab shows no request to `fonts.googleapis.com` or any other host).
- [ ] "₦28,000" and "8″ round" show the ₦ and ″ from "QG Symbols" (DevTools → Computed → Rendered fonts) on desktop and under Android Chrome emulation. No Inter file in `node_modules/@fontsource` or in the build.
- [ ] `tokens.css` has both blocks, and each matches the mock's block value for value, except `--proto-h` (absent) and the three font variables (as Task 1.2 gives them).
- [ ] **Modes.** After `localStorage.clear()`: emulate dark → night; emulate light → day. Press the lamp: the look changes at once and spreads from the button; reload: the choice stays. Reload ten times in each mode on "Slow 4G": never a flash of the other mode, never a white flash. `theme-color` follows the mode.
- [ ] **Effect levels.** `?fx=lite` → `data-fx="lite"`. Emulated reduced motion → lite. In the console, `navigator.hardwareConcurrency` and `deviceMemory` on your machine are above 2 and `data-fx` is `full`.
- [ ] `mode.ts` and `fx.ts` match Task 1.3's code; no component stores the mode in React state or context.
- [ ] `styles.css` starts with `@layer legacy {`; the shop, checkout and admin still work (half-old and odd in night mode is fine at this gate).
- [ ] A test element with class `pat` shows the pattern, aligned, with no seams wider than a hairline, in both modes.
- [ ] `photos.ts`: run the nine checks listed in Task 1.5.
- [ ] `Frame` on a test page: with a product that has a photo, the placeholder shimmers then the photo fades in (throttle the network to see it); with the image request blocked, the brand placeholder shows; with a product that has no photo, the brand placeholder shows. In no case a broken-image icon.
- [ ] `useReady`: `/?slow#/` holds false for about 2.5 seconds, then true; without `?slow` it is true on the first render.
- [ ] Build output: separate chunks for the map and the admin pages; `grep -l leaflet dist/assets/index-*.js` prints nothing. Checkout's map and the admin still work.
- [ ] `season.ts`: temporarily set `SEASON_ON = false`, build: it compiles. Set it back.
- [ ] `npm run shots` produces 28 files; `npm run perf` runs to the end and prints every measure (it may print `OVER` at this gate).
- [ ] The favicon shows the logomark; the splash shows the logomark on the right ground before React starts (throttle to see it).

## Gate 2: Shop and cart

Compare with mock tab **Shop**, top to bottom, at both widths, in both modes.

- [ ] **Above the fold on a phone:** at 390×844 the script line, headline, lead and both buttons are visible without scrolling, with the demo banner and season bar included, and the top of the cake shows beneath them.
- [ ] **The cake never covers words (rule 1).** `npm run shots` prints `cake overlap … : 0` for 390, 768, 900, 1024 and 1440. Then yourself at `?fx=full`, with each size selected in turn: scroll slowly from the top to the size picker at 1440, at 1024 and at 900; drag the window from 1440 down to 800 and back while part-scrolled. At no moment does the cake touch a heading, paragraph, price, label, placard or button. The size label ("8 inches across") appears only once the cake has landed.
- [ ] **The room, at `?fx=full`, 1440, each mode** (Task 2.3's list): lights on once per session; lamp follows the pointer and returns; tilt and sheen; dust near the lamp only; the cake turns and travels down the right column into the ring; size change is smooth; Loaf stops the turning and squares the frame; scrolling back returns the cake.
- [ ] **The room at 390, `?fx=full`:** no travel; the cake sits on its plinth, turns with scroll, tilts as the lamp drifts.
- [ ] After choosing Loaf and then 8″ while scrolled at the plinth (full, 1440), the cake is centred in the ring and the hero holds no second cake.
- [ ] In `npm run dev` (StrictMode on): the lights-on intro plays on the first load of a new tab and ends; a reload does not replay it.
- [ ] **Lite (`?fx=lite`), both widths:** nothing moves by itself; both desktop cakes are present; the lamp sits on the cake; everything else looks the same as full. The page is complete with JavaScript's room code doing nothing.
- [ ] `room.ts`: the frame loop reads no layout except the two reads in `motes()` (the canvas and the room, as in the mock); it never touches `className` or `classList`; every `refs.x.current` is null-checked where it is used; it stops when the room leaves the screen and when the tab is hidden (add a `console.count` temporarily to see); its cleanup removes every listener and observer.
- [ ] Day mode specifics: primary buttons are maroon with ivory words, never yellow; the script line and eyebrows are teal; the glow reads as a warm patch, with no cone and no grain; the cake's shadow is visible on the ivory wall.
- [ ] Steps ribbon comes after the entrance room: three in a row on desktop, stacked with rules on phones.
- [ ] Hampers: arches, brass picture light, yellow tag, five items in the text, "See all 16 items" opens a two-column list smoothly and the button text changes; rows alternate sides on desktop; each light flickers on once at full, is simply on at lite.
- [ ] Bulk band lavender in both modes; gift section with the paper card (message writes in once); year-round tondos; Find us with real address and contacts; footer with the big stacked wordmark.
- [ ] Cart: add from both sections; the round photo flies to the floating cart (full) or the count bumps (lite); count and toast correct; drawer matches the mock (maroon patterned head, round thumbs, 44px steppers) in both modes.
- [ ] **Loading:** `/?slow#/` shows the shop skeleton as in the mock's "Slow connection" state, and nothing above the fold moves when the real content arrives (watch at 390 and 1440). With `*.webp` blocked, every photo box shows the brand placeholder and a cake can still be added to the cart.
- [ ] **Speed:** `npm run build && npm run preview`, then `npm run perf`: every line `OK`. Paste the output into your verdict.
- [ ] Admin test: sign in, hide the cake, reload the shop: the hero is text only and still looks finished in both modes; the Cakes link is gone from the header. Add a new product in Hampers with one size and no photo: it shows the brand placeholder in an arch and can be bought. Add a second Cakes product: it appears in its own room after the steps. Reset demo.
- [ ] Orders closed test: in Settings set the last day to order to yesterday: the season bar says orders are closed, the hero fact says "Orders closed". Reset.
- [ ] Season test: set `SEASON_ON = false`: no first line in the season bar, off-season copy everywhere, and the page still looks finished. Set it back.
- [ ] Copy matches spec sections 10 and 12 word for word.

## Gate 3: Checkout and confirmation

Compare with mock tabs **Checkout** and **Order confirmed**, in both modes.

- [ ] Diff of `Checkout.tsx`: only JSX and import lines changed, plus the new `CheckoutGate` and `CheckoutSkeleton` below the component. Nothing between the imports and the main `return (` changed except the JSX of the early empty-cart return.
- [ ] No pattern, lamp or dust on the checkout page.
- [ ] Submit the empty form: every error appears under its field in the error colour (read the computed colour of one: it must be `--err`, not `--muted`), fields shake once, the page scrolls to the first error (not hidden under the header). Readable in both modes.
- [ ] Switches slide; gift fields and delivery fields open smoothly; closed fields are not in the page.
- [ ] Typing in the card message updates the handwritten preview on every keystroke; 200 characters fit inside the preview card at 390 wide. The card is paper in both modes.
- [ ] **Pay bar (390):** shows total and Pay while the form is on screen; hides when the real Pay button is on screen; pressing it submits (errors show). In `PayBar.tsx` the keyboard test uses `visualViewport`, not focus. From 900px up the bar never shows.
- [ ] Map: on "Slow 4G" the box shows "Loading the map" at full size, then the real map; the address field works meanwhile. The map is light in both modes; pins are maroon (customer) and teal (shop); the range circle is maroon; dragging the pin is smooth; in-range and out-of-range chips show.
- [ ] Reload the page mid-form: everything typed and the pin are still there (sessionStorage draft still works).
- [ ] Pay → demo payment step (confirm button shows a spinner and cannot be pressed twice) → confirmation. Seal stamps in; ticket overlaps the room; card shown in script; "What happens next" has three steps with the first ticked.
- [ ] Pickup order (QG-24803): no card note, pickup address and Maps link present, third step says "Ready to collect".
- [ ] `/?slow#/checkout` and `/?slow#/order/QG-24817` show their skeletons, then the content, with no jump.
- [ ] The cart button and the lamp button are in the header on checkout.

## Gate 4: Admin

Compare the Orders list and detail with mock tab **Your orders page**, in both modes. Products and Settings have no mock: judge them by the stage file's rules and by "does it look like the same family as Orders".

- [ ] No pattern behind any admin content (only the sign-in page). No script font except card messages. Nothing moves by itself.
- [ ] The lamp button is in the admin bar and on the sign-in page; every admin page is readable in both modes (check each input, the modal, the table, the band rows).
- [ ] Status pills use the five colours in the spec, for all six statuses, plus Live and Hidden, the same in both modes.
- [ ] Phone (390): orders are cards, not a table; every action is reachable with a thumb; nothing scrolls sideways except the filter tabs and the admin nav.
- [ ] Order detail: advance a delivery order and a pickup order through every status; cancel one; "Send to rider on WhatsApp" still builds the same message.
- [ ] Products: edit name, price, sizes, contents, hide and show; upload a photo and see it in the editor in its frame shape and on the shop; remove it.
- [ ] Settings: change a band, notice days and deadline; save; "Saved" shows; checkout reflects it.
- [ ] `/?slow#/admin/orders`, `…/orders/QG-24817`, `…/products`, `…/settings` each show their skeleton, then the content.
- [ ] `npm run perf` still all `OK` (admin code has not leaked into the shop's chunk).

## Final gate

- [ ] Every item of spec section 2 (ease of use), verified by hand on a 390×844 viewport in both modes, and once on a real phone if one is available (a low-cost Android phone is the one that matters).
- [ ] Motion table M1 to M18: each present and matching at full; the effect-level table's Lite column true at `?fx=lite`; all of it still with reduced motion on.
- [ ] Frame-rate guard: Task 5.1's 6× CPU test drops the page to lite by itself.
- [ ] Loading table L1 to L8: each state seen, in both modes.
- [ ] `npm run perf` on the production build: every line `OK`. Paste the output.
- [ ] Contrast: re-read three of Task 5.3's measurements in each mode yourself (muted text on a panel, an input border, the eyebrow).
- [ ] 320px wide: no sideways scroll anywhere.
- [ ] `web/src/styles.css` is gone; the old palette search in Task 5.4 returns nothing; the token check lists only literals the mock has.
- [ ] The production build (`npm run preview`) looks identical to dev at both widths in both modes; fonts and photos load under the relative base.
- [ ] Compare all app screenshots with all mock screenshots one last time. List every remaining difference; each must be on the README's "Allowed differences" list or be an explicit instruction in a stage file.
- [ ] `CLAUDE.md` describes the new look, the modes, the effect levels, the loading seam, the ₦ rule, the season switch, the review scripts and the owed Raffin licence.
- [ ] Tell the user what is still open: Raffin licence, real photos before real payments (shot from above), the "taken from above" follow-up, the owner's yes on the year-round section, Unsplash credit, offline use.
