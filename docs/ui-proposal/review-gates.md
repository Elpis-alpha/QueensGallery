# Review gates

For the reviewing agent (Opus). One gate per stage. The implementer must not start the next stage until you write **PASS**.

## How to review, every gate

1. Read `README.md` (the rules) and `01-design-spec.md`. Read the stage file you are gating.
2. Read the diff for the stage: `git log --oneline main..brand-ui` and `git diff <first commit of the stage>^..HEAD -- web/`.
3. Start the app (`cd web && npm run dev`) and the mock (`cd docs/ui-proposal/mock && python3 -m http.server 5198`). Run `npm run shots` and `npm run shots -- --mock` in `web/`. Look at the PNGs in `web/.shots/`: each app screen next to its mock screen, at 390 and at 1360.
4. Then use the app by hand in a browser at 390 wide for the stage's flows. Screenshots do not show motion or behaviour.
5. Write your verdict as a list. Each finding has: where (file and line, or screen and width), what is wrong, what the mock or spec says, and a severity:
   - **Blocker:** breaks a rule in the README, a behaviour, an ease-of-use rule, or is visibly different from the mock in layout, colour, type or copy.
   - **Fix:** small visual difference (a few pixels of spacing, a slightly different shadow).
   - **Note:** an observation, no action needed.
   The gate passes when there are no Blockers and no Fixes left. Notes do not block.
6. If the implementer says the plan is wrong or impossible somewhere, do not let them improvise: decide from the mock, record the decision at the bottom of the stage file under a heading "Decisions at the gate", and carry on. If you cannot decide from the mock and spec, stop and ask the user.

## Always check (every gate)

- [ ] `npm run build` passes with no TypeScript errors or warnings about unresolved assets.
- [ ] `npm run shots` prints overflow 0 for every page and no console errors.
- [ ] Rule 2: no behaviour changed. Spot-check by reading the diff of any file under "Do not touch" (rule 3): it should be empty or exactly what the plan allowed.
- [ ] Rule 6 and 11: search the diff for `font-weight` on headings and prices (must be 400 or absent) and for the characters `✓ → ← ↗` in `.tsx` files (must be none).
- [ ] Rule 12: in DevTools, inspect three restyled elements from this stage (pick the ones most changed). No declaration from `@layer legacy` is applied to them. Then `grep` `styles.css` for two class names this stage took over: no rules left.
- [ ] No colour literal outside `tokens.css` except the ones the plan names (`#fff`, `#1d0c10`, `#e9d8cf`, `#efe6da`, `#f8dcd8`, `#f6dfe4`, `#ece3dc`, `#6b5b54`, `#4a2459`, `#5b4a00`, the temporary bridge inside `@layer legacy`, and `rgba(…)` shades of the brand colours copied from the mock).
- [ ] No new package beyond the four in Task 1.1.
- [ ] Ease of use: at 390×844, can you do the stage's main job with one thumb, without waiting for any animation, and without guessing what anything does?

## Gate 1: Foundation

- [ ] Fonts: headings are Raffin, text is Aileron, both load from the bundle (Network tab shows no request to `fonts.googleapis.com`).
- [ ] Type "₦28,000" and "8″ round" appear with the ₦ and ″ from Inter (DevTools → Computed → Rendered fonts shows "Inter" for those glyphs), on Android Chrome emulation and on desktop.
- [ ] `tokens.css` `:root` matches the mock's `:root` value for value, except the three font variables, which are as Task 1.2 gives them.
- [ ] `styles.css` starts with `@layer legacy {`; the shop, checkout and admin still work and are readable (half-old is fine).
- [ ] A test element with class `pat` on a maroon background shows the pattern, aligned, with no seams wider than a hairline.
- [ ] `photos.ts`: run the seven checks listed in Task 1.4.
- [ ] `Frame` with a product that has no photo shows the maroon patterned placeholder with the logomark.
- [ ] `season.ts`: temporarily set `SEASON_ON = false`, build: it compiles. Set it back.
- [ ] The favicon shows the logomark.

## Gate 2: Shop and cart

Compare with mock tab **Shop**, top to bottom, at both widths.

- [ ] **Above the fold on a phone:** at 390×844 the script line, headline, lead and both buttons are visible without scrolling.
- [ ] Hero: cake overlaps the hero's bottom edge by roughly a third of its height on desktop; the mini label overlaps the cake's lower left; no yellow stroke crosses text at 390, 768, 1024, 1360.
- [ ] The cake turns smoothly while scrolling and is still when the page is still.
- [ ] Steps ribbon: three in a row on desktop, stacked with rules on phones.
- [ ] Exhibit: the highest-priced size (8″) is selected on load. Selecting 6″ makes the cake visibly smaller (about three quarters), Loaf changes the frame to a rounded rectangle and hides the dimension line; the price changes with a roll; the selected chip is maroon with a yellow shape.
- [ ] Hampers: arches, yellow tag, five items in the text, "See all 16 items" opens a two-column list smoothly and the button text changes.
- [ ] Bulk band lavender, gift section with the card on mint (message writes in once), year-round tiles round, Find us teal with real address and contacts, footer maroon with the big stacked wordmark.
- [ ] Cart: add from both sections; the round photo flies to the floating cart; count and toast correct; drawer matches the mock (maroon patterned head, round thumbs, 44px steppers).
- [ ] Admin test: sign in, hide the cake, reload the shop: the hero is text only and still looks finished (no empty circle, no big gap before the steps); the Cakes section and its header link are gone. Add a new product in Hampers with one size and no photo: it shows the brand placeholder in an arch and can be bought. Reset demo.
- [ ] Orders closed test: in Settings set the last day to order to yesterday: the season bar says orders are closed, the hero fact says "Orders closed". Reset.
- [ ] Season test: set `SEASON_ON = false`: no first line in the season bar, no lights, off-season copy everywhere, and the page still looks finished. Set it back.
- [ ] Copy matches spec section 10 word for word.

## Gate 3: Checkout and confirmation

Compare with mock tabs **Checkout** and **Order confirmed**.

- [ ] Diff of `Checkout.tsx`: only JSX changed. Nothing between the top of the file and the main `return (` changed except the JSX of the early empty-cart return.
- [ ] Submit the empty form: every error appears under its field in red, fields shake once, the page scrolls to the first error, the summary shows "Please check the fields marked in red."
- [ ] Switches slide; gift fields and delivery fields open smoothly; closed fields cannot be reached with Tab.
- [ ] Typing in the card message updates the handwritten preview on every keystroke; 200 characters fit inside the preview card at 390 wide.
- [ ] Map: real map renders inside the rounded box (not the mock's drawing); pins are maroon (customer) and teal (shop); the range circle is maroon; dragging the pin is smooth; in-range and out-of-range chips show.
- [ ] Reload the page mid-form: everything typed and the pin are still there (sessionStorage draft still works).
- [ ] Pay → demo payment step → confirmation. Seal stamps in; ticket overlaps the maroon band; card shown in script; "What happens next" has three steps with the first ticked.
- [ ] Pickup order (QG-24803): no card note, pickup address and Maps link present, third step says "Ready to collect".
- [ ] The cart button is still in the header on checkout.

## Gate 4: Admin

Compare the Orders list and detail with mock tab **Your orders page**. Products and Settings have no mock: judge them by the stage file's rules and by "does it look like the same family as Orders".

- [ ] No pattern behind any admin content (only the sign-in page background). No script font except card messages.
- [ ] Status pills use the five colours in the spec, for all six statuses, plus Live and Hidden.
- [ ] Phone (390): orders are cards, not a table; every action is reachable with a thumb; nothing scrolls sideways except the filter tabs.
- [ ] Order detail: advance a delivery order and a pickup order through every status; cancel one; "Send to rider on WhatsApp" still builds the same message.
- [ ] Products: edit name, price, sizes, contents, hide and show; upload a photo and see it in the editor in its frame shape and on the shop; remove it.
- [ ] Settings: change a band, notice days and deadline; save; "Saved" shows; checkout reflects it.

## Final gate

- [ ] Every item of spec section 2 (ease of use), verified by hand on a 390×844 viewport, and once on a real phone if one is available.
- [ ] Motion table M1 to M16: each present and matching, and each absent with reduced motion on.
- [ ] `web/src/styles.css` is gone; the old palette search in Task 5.3 returns nothing.
- [ ] The production build (`npm run preview`) looks identical to dev at both widths; fonts and photos load under the relative base.
- [ ] Compare all app screenshots with all mock screenshots one last time. List every remaining difference; each must be on the README's "Allowed differences" list.
- [ ] `CLAUDE.md` describes the new look, the ₦ rule, the season switch and the owed Raffin licence.
- [ ] Tell the user what is still open: Raffin licence, real photos before real payments, the owner's yes on the year-round section, Unsplash credit.
