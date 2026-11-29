# Stage 1: Foundation

Read `README.md` and `01-design-spec.md` first. Work in `web/` on branch `brand-ui`. After this stage the app still works, in the new fonts, colours, buttons and fields, and the shared pieces exist for later stages. Pages will look half-old until their own stage; that is expected.

**Made with the proposal (do not recreate; if `git status` shows them untracked, commit them first as `UI proposal, plan and brand assets`):**

- `docs/ui-proposal/` (this plan and the mock)
- `web/src/assets/fonts/Raffin-Regular.woff2` (and the `.otf` source, which nothing imports)
- `web/src/assets/brand/wordmark.svg`, `wordmark-stacked.svg`, `logomark.svg` (single path, `fill="currentColor"`, tight viewBox)
- `web/src/assets/brand/pattern-tile.svg` (57 × 76.2, eight plain paths, no `<use>`, no fill) and `pattern-motif.svg` (one stroke, 28.5 × 38.1)

## File map for the whole project

```
web/src/
  season.ts                     new  1.3  seasonal copy and flags
  photos.ts                     new  1.4  stand-in photos, frame rule, scale rule
  assets/photos/*.webp          new  1.4  stand-in photos
  styles/
    tokens.css                  new  1.2  :root tokens, @font-face, pattern vars
    base.css                    new  1.2  reset, type, .wrap, buttons, fields, .pat, .label, .panel, .note, .pill, motion helpers
    shop.css                    new  2.x  demo banner, season bar, header, hero, steps, sections, footer
    cart.css                    new  2.8  floating cart, toast, drawer
    checkout.css                new  3.x  checkout, map, confirmation
    admin.css                   new  4.x  admin
    index.css                   new  1.2  @imports the files above, in this order
  styles.css                    old; shrinks in every task, deleted in 5.3
  components/
    Brand.tsx                   new  1.5  Wordmark, WordmarkStacked, Logomark, Tick, BagIcon, LockIcon, WhatsAppIcon
    Price.tsx                   new  1.5  <Price amount/>
    Frame.tsx                   new  1.5  <Frame product option?/> replaces Art.tsx
    CardNote.tsx                new  1.5  <CardNote message foot/>
    motion.ts                   new  1.5  useSeen(), reducedMotion()
    Hero.tsx                    new  2.2
    Exhibit.tsx                 new  2.4
    HamperCard.tsx              new  2.5
    Art.tsx                     deleted in 2.9
    cartFx.ts                   rewritten in 2.8
    SiteHeader.tsx, CartDrawer.tsx   restyled in 2.1, 2.8
  pages/…                       restyled in stages 2 to 4
web/scripts/shots.mjs           new  1.6  screenshots for review
```

## How old and new CSS live together (read this twice)

`web/src/styles.css` (old) stays imported until Task 5.3, so pages not yet restyled keep working. Two mechanisms stop the old rules from spoiling the new look:

1. **Layer.** Task 1.2 wraps the whole of `styles.css` in `@layer legacy { … }`. Rules outside a layer always beat rules inside one, whatever their specificity. So wherever a new rule and an old rule set the same property, the new one wins.
2. **Delete as you go.** A layer does not stop an old rule from applying properties the new rule does not mention (an old `display: grid` or `margin-top: -28px` would still leak through). So **every task that restyles a component ends with the step "Delete the old rules"**, which means:
   - For every class name in the JSX you just rewrote, and every class name you removed from JSX, search `styles.css` for rules whose selector contains that class.
   - Delete each such rule (including copies inside `@media` blocks), **unless** the class is still used, with its old look, by a `.tsx` file not restyled yet. To check: `grep -rn "class-name" web/src --include=*.tsx`.
   - If a deleted rule held something that is not about looks and is still needed (`scroll-margin-top`, `z-index`, `isolation`, `position: sticky`), move that declaration into the new rule.

   The gate reviewer checks this in DevTools: **no declaration from `@layer legacy` may show as applied (not struck through) on any element a finished task restyled.**

---

## Task 1.1: Packages

**Files:** `web/package.json`, `web/package-lock.json`

- [ ] In `web/`: `npm i @fontsource/aileron @fontsource/lavishly-yours @fontsource/inter`
- [ ] `npm i -D playwright` then `npx playwright install chromium`
- [ ] `npm run build` passes.
- [ ] Commit: `Fonts and screenshot tool packages`

No other packages are added in this project.

## Task 1.2: Tokens, fonts and base styles

**Files:** create `web/src/styles/tokens.css`, `base.css`, `index.css`, and empty `shop.css`, `cart.css`, `checkout.css`, `admin.css`; modify `web/src/styles.css`, `web/src/main.tsx`, `web/index.html`, class names in `.tsx` files; create `web/public/favicon.svg`.

- [ ] **`tokens.css`.** Copy the whole `:root { … }` block from `mock/src/styles.css` (colours, radii, easings, shadows, gutters, `color-scheme`). Replace its three font variables with the ones below, and add the pattern variables and font faces:

```css
:root {
  /* "QG Symbols" comes first: it only ever supplies the four characters in its unicode-range. */
  --display: "QG Symbols", "Raffin", Georgia, serif;
  --body: "QG Symbols", "Aileron", system-ui, -apple-system, "Segoe UI", sans-serif;
  --script: "Lavishly Yours", cursive;
  --tile: url("../assets/brand/pattern-tile.svg");
  --motif: url("../assets/brand/pattern-motif.svg");
}
@font-face { font-family: "Raffin"; font-weight: 400; font-style: normal; font-display: swap;
  src: url("../assets/fonts/Raffin-Regular.woff2") format("woff2"); }
/* The brand fonts have no naira sign or inch mark. Inter supplies those, plus minus and times so all four match. */
@font-face { font-family: "QG Symbols"; font-weight: 400; font-style: normal; font-display: swap;
  src: url("../../node_modules/@fontsource/inter/files/inter-latin-ext-400-normal.woff2") format("woff2");
  unicode-range: U+20A6; }
@font-face { font-family: "QG Symbols"; font-weight: 400; font-style: normal; font-display: swap;
  src: url("../../node_modules/@fontsource/inter/files/inter-latin-400-normal.woff2") format("woff2");
  unicode-range: U+2033, U+2212, U+00D7; }
```

  Repeat that pair for weights 600 and 700 (files `…-600-normal.woff2`, `…-700-normal.woff2`): six "QG Symbols" rules in all. Checked on 29 Nov 2026: `₦` is only in Inter's `latin-ext` file; `″ − ×` are in the `latin` file; `✓` and arrows (`→ ← ↗`) are in **none** of the fonts, so never type those characters in the UI: use `<Tick/>` for a tick and no arrows at all.

- [ ] **`base.css`.** Copy from `mock/src/styles.css`, values unchanged, in this order:
  1. From `* { box-sizing…` to the end of the `/* Buttons */` block: reset, `[hidden]`, `html`, `body`, headings, `p`, `a`, form elements, `img`, focus rings, `.wrap`, `.muted`, `.small`, `.script`, `.naira`, `.num`, `svg.ico`, `.pat`, every `.btn` rule, `.link`, `.btn.is-added`.
  2. `.label`, `.label--mini` and its children.
  3. `.panel`, `.panel + .panel`, `.panel__title`.
  4. `.field` and all its rules, `.grid2` and its 640px rule, `.check` and `.check input`, `@keyframes shake` (in the mock's Checkout block; they are shared with the admin).
  5. `.note`, `.note__msg`, `.note__foot`.
  6. `.pill` and its five variants; `.row`, `.row--total`; `.facts`.
  7. `.count`, `.is-bump`, `@keyframes bump`.
  8. Motion helpers, rewritten for the app (the mock's `.js` and `.view.is-on` ancestors do not exist here). Write exactly:

```css
.hang { transform: rotate(var(--tilt, -2.4deg)); transform-origin: 50% 0; }
.hang.is-seen { transform: none; transition: transform 0.9s var(--ease-spring); }
.rise { animation: rise 0.9s var(--ease-out) backwards; animation-delay: calc(var(--i, 0) * 0.09s); }
@keyframes rise { from { transform: translateY(26px); opacity: 0; } }
.write { clip-path: inset(0 100% 0 0); }
.write.is-seen { clip-path: inset(0 0 0 0); transition: clip-path 2.2s cubic-bezier(0.5, 0, 0.3, 1) 0.25s; }
@media (prefers-reduced-motion: reduce) {
  *, *::before, *::after { animation-duration: 0.01ms !important; animation-delay: 0s !important; animation-iteration-count: 1 !important; transition-duration: 0.01ms !important; }
  .hang { transform: none; }
  .write { clip-path: none; }
  .lit { opacity: 0.35; }
}
```

  `.hang` must come **after** `.note` in the file (both set `transform`; the later one wins). Do **not** copy `.proto`, `.view`, `body::before`, the `::view-transition-*` rules or the `vt-*` keyframes. Add at the end: `.btn:disabled { opacity: 0.6; cursor: default; }`.
- [ ] **`index.css`:**

```css
@import "@fontsource/aileron/400.css";
@import "@fontsource/aileron/600.css";
@import "@fontsource/aileron/700.css";
@import "@fontsource/lavishly-yours/400.css";
@import "./tokens.css";
@import "./base.css";
@import "./shop.css";
@import "./cart.css";
@import "./checkout.css";
@import "./admin.css";
```

- [ ] **`styles.css` (old):** put `@layer legacy {` as the first line and `}` as the last, so every old rule is inside the layer. Then **delete the old rules** that `base.css` now owns: the `:root` block, `*`, `html`, `body`, `h1, h2, h3` and the three size rules, `p`, `a`, `button`, `input, select, textarea`, `img`, `.wrap`, `.muted`, `.small`, `.num`, every `.btn` rule, `:focus-visible`, `.panel`, `fieldset.panel`, every rule whose selector starts with `.field` or contains `.field ` (but keep the selectors `.option-row input` and `.place-search input` by rewriting that shared rule to just those two), `.field-row` (both places), both `.check` rules, `.facts` rules.
  The remaining old rules use tokens that no longer exist. As the first rule inside `@layer legacy` add a temporary bridge so they keep rendering: `:root { --cranberry: #532029; --cranberry-dark: #3a1119; --cranberry-soft: #f6dfe4; --gold: #c8963e; --gold-soft: #f4e6d4; --pine: #386150; --pine-soft: #caf7e2; --cream: #fdf4eb; --gold-ink: #8a5a12; --radius: 14px; --shadow: 0 1px 2px rgba(42, 29, 26, 0.06), 0 8px 24px rgba(42, 29, 26, 0.06); }`. It disappears with the file.
- [ ] **Class renames in every `.tsx` file** (search and replace, whole word): `btn--primary` → `btn--maroon`; `btn--ghost` → `btn--line`; `btn--light` → `btn--yellow`; `btn--outline-light` → `btn--line-light`; `field-row` → `grid2`.
- [ ] **`main.tsx`:** keep `import "./styles.css";` and add `import "./styles/index.css";` on the line after it. In `ScrollToTop`, change the call to `window.scrollTo({ top: 0, left: 0, behavior: "instant" });` (the block-body effect stays).
- [ ] **`web/index.html`:** remove the three Google Fonts `<link>` tags. Viewport meta becomes `width=device-width, initial-scale=1.0, viewport-fit=cover`. `<meta name="theme-color" content="#532029" />`. Replace the favicon link with `<link rel="icon" type="image/svg+xml" href="./favicon.svg" />`. Create `web/public/favicon.svg`: `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 64 64"><rect width="64" height="64" rx="14" fill="#532029"/><g transform="translate(12 14.6) scale(0.2566) translate(-120.6 -130.4)" fill="#fdf4eb"><path d="…the d attribute of logomark.svg…"/></g></svg>`.
- [ ] `npm run dev`; open the shop, checkout and admin. Expected: body text Aileron, headings Raffin, ivory page, maroon pill buttons, fields in the new look, nothing unreadable or broken. Every ₦ looks the same on every line.
- [ ] `npm run build` passes. Commit: `Brand tokens, fonts and base styles`

## Task 1.3: Season settings

**Files:** create `web/src/season.ts`.

- [ ] Write this shape, filling every string from spec sections 9 and 10:

```ts
export interface SeasonCopy {
  scriptTitle: string;          // hero script line
  lead: string;                 // hero paragraph
  lights: boolean;              // yellow strokes in the hero pattern
  barPrefix: string | null;     // "Christmas orders close"; the bar adds the date in <strong>. null = no first line
  cakes: { title: string; sub: string };
  hampers: { title: string; sub: string };
  cardPlaceholder: string;
}
export const CHRISTMAS: SeasonCopy = { /* Christmas column; lights: true; barPrefix: "Christmas orders close" */ };
export const OFF_SEASON: SeasonCopy = { /* fallback column; lights: false; barPrefix: null */ };
export const SEASON_ON = true;                       // false = off-season
export const copy: SeasonCopy = SEASON_ON ? CHRISTMAS : OFF_SEASON;
export const SHOW_YEAR_ROUND = true; // the "In the kitchen all year" section; awaiting the owner's yes
```

- [ ] `npm run build` passes. Commit: `Season settings`

## Task 1.4: Stand-in photos and frame rules

**Files:** copy `docs/ui-proposal/mock/img/*.webp` and `credits.json` to `web/src/assets/photos/`; create `web/src/photos.ts`.

- [ ] Exports (implement exactly these signatures):

```ts
import type { Product, ProductOption } from "./data";
export type FrameShape = "tondo" | "loaf" | "arch";

/** The photo to show: the owner's upload if there is one, else a stand-in, else undefined. */
export function photoFor(product: Product, option?: ProductOption): string | undefined;

/** "loaf" if the option label contains "loaf" (any case); else "arch" if product.category !== "Cakes"; else "tondo". Without an option, uses the product's first option. */
export function frameFor(product: Product, option?: ProductOption): FrameShape;

/** Inches read from a label like 6″ round, 8" round, 8 inch, 10in. undefined if none. */
export function inchesOf(label: string): number | undefined;

/** Width of the piece on the stage, in percent: inches / 8 * 76, clamped to 50..80. No inches: 70. */
export function stageWidth(label: string): number;

export const SHOW_STAND_IN_CREDIT = true; // footer's Unsplash line; set false once her own photos are up
export const YEAR_ROUND: { title: string; sub: string; photo: string; alt: string }[];
```

- [ ] Stand-in table inside `photos.ts` (import each file so Vite hashes it):

| Product id | Option id | File |
| --- | --- | --- |
| `christmas-cake` | `loaf` | `loaf.webp` |
| `christmas-cake` | `6in` | `cake-round-b.webp` |
| `christmas-cake` | `8in`, any other, or no option | `cake-round.webp` |
| `santa-4-family` | any | `hamper-family.webp` |
| `santa-4-friends` | any | `hamper-friends.webp` |

  `YEAR_ROUND`: the three tiles from spec section 10 using `waffle.webp`, `puff.webp`, `cake-side.webp`, with the alt texts from `mock/src/body.html`.
- [ ] Check with a scratch `console.log` in `main.tsx` (remove it after): `inchesOf("6″ round") === 6`, `inchesOf('8" round') === 8`, `inchesOf("Loaf") === undefined`, `stageWidth("8″ round") === 76`, `stageWidth("6″ round") === 57`, `stageWidth("12 inch") === 80`, `stageWidth("Loaf") === 70`. Seven checks, all true.
- [ ] `npm run build` passes. Commit: `Stand-in photos and frame rules`

## Task 1.5: Shared components

**Files:** create `web/src/components/Brand.tsx`, `Price.tsx`, `Frame.tsx`, `CardNote.tsx`, `motion.ts`.

In every component below, join class names safely, for example `["frame", "frame--" + shape, className].filter(Boolean).join(" ")`. Never emit the class "undefined".

- [ ] **`Brand.tsx`:** `Wordmark`, `WordmarkStacked`, `Logomark`, each `({ className, title }: { className?: string; title?: string })`. Import the SVG with `?raw` and render `<span className="brand-svg …" dangerouslySetInnerHTML={{ __html: svg }}/>` (the files are ours and static). With `title`: `role="img"` and `aria-label={title}`; otherwise `aria-hidden="true"`. In `base.css`: `.brand-svg { display: block; line-height: 0; } .brand-svg svg { display: block; width: 100%; height: auto; }`. **The caller always sets the width** of a `.brand-svg`; each task gives it.
  Also export icons, each `({ className }: { className?: string })`, `aria-hidden="true"`, class `ico`: `Tick` = `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.4"><path d="m5 12.5 4.5 4.5L19 7.5"/></svg>`; `BagIcon`, `LockIcon`, `WhatsAppIcon` with the paths from `mock/src/body.html` (search `<svg class="ico"`).
- [ ] **`Price.tsx`:** `Price({ amount, className }: { amount: number; className?: string })` → `<span className="num …"><span className="naira">₦</span>{amount.toLocaleString("en-NG")}</span>`. Only for large Raffin prices; body text keeps `naira()` from `format.ts`.
- [ ] **`Frame.tsx`:**

```ts
interface FrameProps {
  product?: Product;            // undefined = the brand placeholder
  option?: ProductOption;
  shape?: FrameShape | "thumb"; // default: frameFor(product, option); "thumb" = small circle for any product
  className?: string;
  alt?: string;                 // default: product name (+ ", " + option label when the product has several options). Pass "" for thumbnails that sit beside their text.
  eager?: boolean;              // default false → loading="lazy"
  children?: React.ReactNode;   // rendered after the image (e.g. the hamper tag)
  style?: React.CSSProperties;
}
export const Frame = forwardRef<HTMLDivElement, FrameProps>(…);
```

  Renders `<div ref className="frame frame--{shape} …" style>` containing `<img src alt loading decoding="async">` when `product` and `photoFor(product, option)` exist, else `<div className="frame__blank pat"><Logomark/></div>`; then `children`. In `base.css`:

```css
.frame { position: relative; overflow: hidden; background: var(--maroon); }
.frame img { width: 100%; height: 100%; object-fit: cover; display: block; }
.frame--tondo, .frame--thumb { aspect-ratio: 1; border-radius: 50%; }
.frame--loaf { aspect-ratio: 4 / 3; border-radius: 26px; }
.frame--arch { aspect-ratio: 4 / 4.6; border-radius: 999px 999px var(--r-panel) var(--r-panel); }
.frame--thumb { flex: none; }
.frame__blank { position: absolute; inset: 0; display: grid; place-items: center; color: var(--ivory); }
.frame__blank .brand-svg { width: 40%; }
```

- [ ] **`CardNote.tsx`:**

```ts
interface CardNoteProps {
  message: string;
  foot: string;
  className?: string;        // on the .note
  msgClassName?: string;     // on the .note__msg (e.g. "write")
  msgRef?: React.Ref<HTMLParagraphElement>; // on the .note__msg
  mark?: boolean;            // show the logomark in the foot; default true
  style?: React.CSSProperties;
  "aria-hidden"?: boolean;
}
export const CardNote = forwardRef<HTMLDivElement, CardNoteProps>(…);
```

  Markup: `<div ref className="note …" style aria-hidden><p ref={msgRef} className="note__msg …">{message}</p><div className="note__foot"><span>{foot}</span>{mark && <Logomark/>}</div></div>`. Add class `note--long` to the `.note` when `message.length > 120`. In `base.css`: `.note__foot .brand-svg { width: 30px; color: var(--maroon); }` and `.note--long .note__msg { font-size: 1.25rem; }`.
- [ ] **`motion.ts`:**

```ts
export const reducedMotion = (): boolean => window.matchMedia?.("(prefers-reduced-motion: reduce)").matches ?? false;
/** Adds "is-seen" to the element the first time 35% of it is in view. For .hang frames and .write text. */
export function useSeen<T extends HTMLElement>(): React.RefObject<T>;
```

  `useSeen`: `useRef` plus an effect with a block body: one `IntersectionObserver` (`threshold: 0.35`), unobserve after the first hit, disconnect on cleanup; add the class at once if `IntersectionObserver` is missing or `reducedMotion()`. Call `useSeen` at the top of a component, never inside a condition, a loop or JSX.
- [ ] `npm run build` passes. Commit: `Shared brand components`

## Task 1.6: Screenshot tool

**Files:** create `web/scripts/shots.mjs`; add `"shots": "node scripts/shots.mjs"` to `web/package.json` scripts; add `web/.shots/` to the repo's `.gitignore`.

- [ ] Arguments: optional base URL (default `http://localhost:5173`); optional flag `--mock`.
- [ ] App mode. For widths 390 and 1360 (heights 844 and 900), Chromium, context option `reducedMotion: "reduce"`, capture: `shop` (`/#/`), `checkout` (`/#/checkout`, after clicking the first "Add to cart" on the shop in the same context), `confirmed` (`/#/order/QG-24817`), `admin-orders` (`/#/admin/orders`), `admin-order` (`/#/admin/orders/QG-24817`), `admin-products` (`/#/admin/products`), `admin-settings` (`/#/admin/settings`). Before the admin pages, open `/#/admin` and click "Sign in" (any password works; the session lives in `sessionStorage`, so stay in the same page).
- [ ] Before each capture: scroll to the bottom in steps of one viewport height (100ms pause each) and back to the top, so lazy images load; then wait until every `img` on the page has `complete === true`. Then `page.screenshot({ fullPage: true })` to `web/.shots/{name}-{width}.png`.
- [ ] Per page, print `{name} {width}: overflow {document.documentElement.scrollWidth - document.documentElement.clientWidth}` and every console error or page error. Exit code 1 if any overflow is not 0 or any error was printed.
- [ ] `--mock`: the same capture steps for `http://localhost:5198/index.html#shop`, `#checkout`, `#confirmed`, `#orders`, `#blocks`, saved as `mock-{name}-{width}.png` (reload after each hash change).
- [ ] Run `npm run dev` in one terminal and `npm run shots` in another. Expected: 14 PNGs, every overflow 0, no errors, exit code 0.
- [ ] Commit: `Screenshot script for reviews`

**Stop. Gate 1 (`review-gates.md`).**
