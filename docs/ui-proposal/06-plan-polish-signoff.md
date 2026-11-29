# Stage 5: Polish and sign-off

Needs Gate 4 passed.

---

## Task 5.1: Page change and motion audit (Opus)

**Files:** `web/src/styles/base.css`, any component whose motion is off.

- [ ] **M15, done simply.** `HashRouter` cannot use React Router's view transitions, so do not use the View Transitions API (Stage 1 did not copy those rules). Every shop-side page renders its own `<main>`, which remounts on a route change, and the admin's `<main>` is keyed by pathname (Task 4.1). Add to `base.css`: `main { animation: page-in 0.45s var(--ease-out); } @keyframes page-in { from { opacity: 0; transform: translateY(14px); } }`. The shop's `<main>` must **not** run it on top of the hero's own M1: give it class `shop` and add `main.shop { animation: none; }`. The admin sign-in `<main>` keeps it.
- [ ] Walk the motion table (spec section 8) M1 to M16 in the running app beside the mock. For each: same trigger, same duration, same easing, same end state. Fix differences. List in the commit message any motion deliberately left different and why.
- [ ] With the OS set to reduce motion (or DevTools → Rendering → emulate `prefers-reduced-motion`): nothing moves, nothing is missing, the card message text is visible, frames sit straight, the cake does not turn, adding to cart shows no flying photo; the count updates and the toast appears at once.
- [ ] On a throttled profile (DevTools Performance, 4× CPU slowdown) scroll the shop: no long frames from the cake turning. `will-change: transform` is allowed on the hero cake image only; if frames are still long, lower the work (remove the hero image's box-shadow from the rotating element; the shadow belongs on the fixed ring), never add more hints.
- [ ] `npm run build`. Commit: `Page change animation and motion audit`

## Task 5.2: Ease of use and accessibility pass

- [ ] Go through spec section 2, items 1 to 10, one by one, in the running app at 390×844. Fix anything that fails.
- [ ] Keyboard only: Tab through shop → add → cart → checkout → pay. Every control is reachable, the focus ring is visible on every ground (teal ring on light, yellow on `.on-dark`), the drawer's controls are not reachable while it is closed (`visibility: hidden` stays on the closed drawer).
- [ ] Measure every touch target in the list: header cart and nav links, "Open in Google Maps" and the other Find us links, footer contact links, size chips, Add to cart, "See all" link, qty − and +, drawer ×, toast button, floating cart, switches, day chips, date input, checkbox rows (the whole label row is at least 44px tall), admin tabs, admin row actions. All ≥ 44×44.
- [ ] Zoom the browser to 200% at 1360 wide: nothing overlaps or is cut off.
- [ ] Images: every `<img>` has `alt` (empty for thumbnails beside their text), `width` and `height` attributes or an `aspect-ratio` box, `decoding="async"`, and `loading="lazy"` except the hero cake.
- [ ] `npm run build`. Commit: `Ease of use and accessibility fixes`

## Task 5.3: Remove the old styles

**Files:** delete `web/src/styles.css`; `web/src/main.tsx`; the new CSS files.

- [ ] By now `styles.css` should be nearly empty (each task deleted its old rules). Delete the file and remove `import "./styles.css";` from `main.tsx`. Run the app and `npm run shots`.
- [ ] Anything that now looks unstyled was still leaning on an old rule. For each, move that rule into the right new file (likely ones: `.btn:disabled`, `.wa-link--pending`, `.contact-lines`, `.icon-btn`, `.map` height and `isolation`, `.map-pin*`, `.place-search*`, `.money`, `.unit`, `.file-btn`, `.option-row`, `.band-row`, the sticky rule on the admin bar), rewriting colours to tokens.
- [ ] Search for dead class names: for every class in `web/src/**/*.tsx`, there is a rule in `web/src/styles/`; for every rule, there is a use. Remove orphans on both sides.
- [ ] Search `web/src` and `web/index.html`, ignoring case (`grep -rniE`), for the old palette and fonts: `#7a1f2b|#5c1520|#c8963e|#2f4a3a|#fbf5ec|#b3261e|cranberry|--gold|--pine|--cream|Fraunces|legacy`. Zero matches. Also search the `.tsx` files for the characters `✓ → ← ↗`: zero matches.
- [ ] `npm run build`; `npm run shots`; compare every screenshot with the ones from Gate 4: no visual change. Report sizes from `npm run build` output (gzip column): CSS under 20 KB gzip; JS within 25 KB gzip of `main`'s build (the inlined logo SVGs account for most of the growth). Commit: `Remove the old stylesheet`

## Task 5.4: Speed

- [ ] Preload Raffin. Vite hashes asset names, so do it from `main.tsx`: `import raffin from "./assets/fonts/Raffin-Regular.woff2?url"`, then before rendering create a `<link>` with `rel = "preload"`, `as = "font"`, `type = "font/woff2"`, `crossOrigin = "anonymous"` (required, or the font downloads twice), `href = raffin`, and append it to `document.head`.
- [ ] `npm run build`; check `dist/assets`: no photo over 300 KB (if one is, re-export it at WebP quality 72, long edge at most 1000px), and no `.otf` file (nothing imports the `.otf`; it stays in the repo as the source).
- [ ] Commit: `Preload the heading font`

## Task 5.5: Docs

**Files:** `CLAUDE.md`, `CHANGELOG.md`, `README.md` (repo root), `docs/design/README.md`.

- [ ] `CLAUDE.md`: in "The demo", replace the line about `components/Art.tsx` with: photos come from the owner's upload, else stand-ins in `web/src/assets/photos/` (`photos.ts`), else a brand placeholder. Add a short section "Look and feel" pointing to `docs/ui-proposal/01-design-spec.md`, naming the three fonts, the ₦ rule (Inter by `unicode-range`; `<Price>` for large prices; never a typed ✓), `season.ts` and how to switch the season off, and that Raffin's licence is owed. Replace the "Earlier visual review" section with one line: `docs/design/` is superseded by `docs/ui-proposal/`. In "Not yet reflected", remove the points this project covers.
- [ ] `CHANGELOG.md`: one entry in the file's existing style.
- [ ] `docs/design/README.md`: add at the very top: "Superseded on 29 Nov 2026 by `docs/ui-proposal/`. Kept for history."
- [ ] Commit: `Docs for the brand UI`

## Task 5.6: Final screenshots

- [ ] `npm run dev`, start the mock server (README), `npm run shots` and `npm run shots -- --mock`.
- [ ] Build the production bundle and serve it (`npm run build && npm run preview`), then run `npm run shots http://localhost:4173` to confirm the built site matches the dev one (fonts and images resolve under `base: "./"`).

**Stop. Final gate (`review-gates.md`). After it passes, open a pull request from `brand-ui` to `main`; do not merge it yourself.**
