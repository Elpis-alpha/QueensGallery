# Stage 2: Shop and cart

Needs Gate 1 passed. Reference: mock tab **Shop**, `mock/src/body.html` between `<!-- SHOP -->` and `<!-- CHECKOUT -->`, and the cart markup at the end of that file. CSS goes in `web/src/styles/shop.css` (tasks 2.1 to 2.7) and `cart.css` (2.8), copied from the matching comment-headed blocks of `mock/src/styles.css`.

How to port a block: copy the CSS rules unchanged; turn the mock's HTML into JSX with the same class names; replace hard-coded text and numbers with data from the store; keep every existing handler and aria attribute from the current component. Selectors that start with `.view.is-on` or `.js` lose that prefix. **Every task ends with "Delete the old rules"** as defined in Stage 1 ("How old and new CSS live together"); each task names the main ones, but the grep in that section is what decides.

Things in the mock that are **not** in the app: the dark `.proto` tab bar, `.view` wrappers, `data-scroll`, `data-add`, `data-inside`, `data-open-cart`, `data-count` attributes (the mock's own wiring; use React state and the store instead).

---

## Task 2.1: Shell (demo banner, season bar, header, footer)

**Files:** `web/src/components/SiteHeader.tsx`, `web/src/styles/shop.css`. Mock blocks: `/* Season bar and header */`, `/* Footer */`.

- [ ] **`DemoBanner`:** same text and link as today, without the arrow character. Style: background `#1d0c10`, text `#e9d8cf`, link `var(--yellow)`, 0.82rem, centred, padding `0.45rem` and the side gutters. Class stays `.demo-banner`; add the rule to `shop.css`.
- [ ] **New `SeasonBar`** (export from `SiteHeader.tsx`, render in `ShopLayout` in `main.tsx` between `DemoBanner` and `SiteHeader`, on every shop-layout route): mock `.season`. First span only when `copy.barPrefix` is not null and `delivery.deadline` is set: `{copy.barPrefix} <strong>{longDate(delivery.deadline)}</strong>`; if `ordersClosed(delivery.deadline)` it reads `Orders closed on <strong>{date}</strong>` instead (this one shows off-season too). Second span: "Delivery across Ile-Ife, or free pickup". The bar is not sticky.
- [ ] **`SiteHeader`:** mock `.head`. Left: `<Link to="/" className="head__logo"><Wordmark title="Queens Gallery, home"/></Link>`; replace the mock's `.head__logo svg` height rules with `.head__logo .brand-svg { width: 149px; }`, and `129px` under 720px (the wordmark is 6.78 times as wide as it is tall, so 149px wide is 22px tall and 129px is 19px). Right `.head__nav`: let `onShop` = the pathname is neither `/checkout` nor starts with `/order` (the catch-all route also shows the shop). When `onShop`: links "Cakes" (only if a visible product has category Cakes), "Hampers" (only if a visible product has another category) and "Find us", read from `useStore().products`, that scroll with `document.getElementById(id)?.scrollIntoView({ behavior: reducedMotion() ? "auto" : "smooth" })` to `Cakes`, `Hampers`, `find`. On `/checkout`: `<span className="trust"><LockIcon/>Secure checkout</span>` instead (hidden under 720px). On `/order/…`: nothing. The cart button (`.cart-btn`, `BagIcon`, "Cart", `.count`) is always there, with today's `onClick` and `aria-label`. Add to the mock's rules: `.head { position: sticky; top: 0; z-index: 20; }`.
  Allowed differences from the mock: the cart button stays on the checkout header (nothing a shopper can do today is removed), and the demo banner, season bar and footer appear on checkout and confirmation as they do today.
- [ ] **`SiteFooter`:** mock `.foot`. `WordmarkStacked` in ivory, script line, base line and the stand-in credit (spec section 10; `SHOW_STAND_IN_CREDIT` from `photos.ts`). Contact and address move out of the footer into "Find us" (Task 2.7), which only exists on the shop page; so on `/checkout` and `/order/:ref` the footer adds one more line above the base line: `<ContactLines/>` (existing component), styled ivory with yellow links. Under 640px keep `padding-bottom: 104px` for the floating cart.
- [ ] Delete the old rules: `.demo-banner*`, `.site-header*`, `.brand*` (keep `.brand--center` and `.brand--small` rules until Task 4.1 if `AdminLayout.tsx` still uses them), `.cart-btn*`, `.site-footer` (both places), `.contact-lines*`. Re-home in `shop.css`: `.contact-lines { display: flex; flex-wrap: wrap; gap: 0.4rem 1.25rem; } .foot .contact-lines a, .foot .wa-link { color: var(--yellow); font-weight: 600; display: inline-block; padding-block: 0.65rem; }` and `.wa-link { color: var(--teal); font-weight: 600; } .wa-link--pending { text-decoration: underline dotted; cursor: help; }`.
- [ ] Verify at 390 and 1360: header sticks; logo crisp; links scroll; cart opens. `npm run build`. Commit: `Brand header, season bar and footer`

## Task 2.2: Hero

**Files:** `web/src/pages/Shop.tsx` (hero part), new `web/src/components/Hero.tsx`, `shop.css`. Mock block: `/* Hero */`, `/* Wall label */` is already in base.

- [ ] `Hero({ featured }: { featured?: Product })`, where `Shop` passes the first visible product in category **Cakes** that has a photo (`photoFor(product)` is defined), else `undefined`. With `undefined` the hero is text only (below).
- [ ] Markup follows the mock's `<section class="hero pat on-dark" id="hero">`. Text: script line `copy.scriptTitle`; h1 "An edible masterpiece for your table."; lead `copy.lead`; buttons "Shop cakes" (`.btn--yellow`) and "Shop hampers" (`.btn--line-light`) with today's scroll handlers, each shown only if that group exists; facts `<dl class="hero__facts">` per spec section 10, built from `delivery` (`feeRange` output with "–" replaced by " to "). Leave out the "Order by" fact when there is no `deadline`, and the "Delivery in Ife" fact when there are no bands.
- [ ] Art: if `featured`, `<div className="hero__art">` with `<div className="tondo"><img ref={turnRef} …></div>` using `photoFor(featured)` (no option: the default photo), `loading="eager"`, `width` and `height` 1000, and the mini label (`<a className="label label--mini hero__label">`: name, then, if it has several options, their labels joined with ", " and " or " before the last, then ", from " + `naira(lowest price)`; with one option just "From " + price), which scrolls to `#Cakes`. (The label text therefore reads "Loaf, 6″ round or 8″ round, from ₦10,000", not the mock's shorter wording: allowed.) If no `featured`: add class `hero--plain`, render no `.hero__art`, with `.hero--plain .hero__in { grid-template-columns: minmax(0, 1fr); } .hero--plain .hero__text { padding-bottom: clamp(3rem, 7vw, 5.5rem); }`, and the steps section loses its extra top padding (Task 2.3).
- [ ] **M1:** add `rise` classes and `style={{ "--i": n }}` exactly as in the mock (cast the style object to `React.CSSProperties`). The cake's `arrive` animation selector becomes `.hero .tondo` (no `.view.is-on`). The mock sets `will-change: transform` on `.tondo img`; keep it only on `.hero .tondo img`.
- [ ] **M2:** in an effect (block body), unless `reducedMotion()`: a passive `scroll` listener, throttled with `requestAnimationFrame`, sets `turnRef.current.style.transform = rotate(${(scrollY * 0.07).toFixed(2)}deg)`. Remove the listener on cleanup.
- [ ] **M3:** new `Lights` component rendered inside the hero when `copy.lights`. Port `lights()` from `mock/src/app.js` (same numbers: grid 57 × 76.2, half-offset 28.5 × 38.1, count `min(12, max(6, round(cols / 2.2)))`, the `clear` rule that keeps strokes off the text). Positions are computed in an effect from the hero's `offsetWidth/offsetHeight`, stored in state, and recomputed on resize (debounced 200ms). Render `<i className="lit" style={{ left, top, animationDelay, animationDuration }} aria-hidden="true"/>`.
- [ ] Delete the old rules: every `.hero*` rule including `.hero::after`, `.hero h1`, `.hero .eyebrow`, and the phone copies; `.eyebrow` only if no `.tsx` uses it any more.
- [ ] Verify: at 390×844 both buttons are fully visible without scrolling (demo banner and season bar included). The cake overlaps the hero's bottom edge. No yellow stroke crosses any text at 390, 768, 1360. `npm run build`. Commit: `Hero`

## Task 2.3: How it works

**Files:** `Shop.tsx`, `shop.css`. Mock block: `/* How it works */`.

- [ ] Replace the three `.steps > div` boxes with the mock's `<section class="steps wrap" aria-label="How ordering works"><ol>…`. Strings from spec section 10. The large top padding exists to clear the overhanging hero cake; when the hero has no art add class `steps--flush`, written as `.steps.steps--flush { padding-top: clamp(2rem, 5vw, 3.5rem); }` so it also beats the phone rule.
- [ ] Delete the old rules: every `.steps*` rule (both places).
- [ ] `npm run build`. Commit: `Steps ribbon`

## Task 2.4: Cake exhibit (Opus)

**Files:** new `web/src/components/Exhibit.tsx`, `Shop.tsx`, `shop.css`. Mock blocks: `/* Sections */`, `/* The cake exhibit */`.

Every visible product in category **Cakes** renders as one `Exhibit`. The section head (`.sec__head`) uses `copy.cakes.title` and `.sub`; section `id="Cakes"` stays.

- [ ] `Exhibit({ product, flip }: { product: Product; flip?: boolean })`. State: `optionId`, starting at the **highest-priced** option (first one on a tie) so the largest cake shows first; this is a deliberate change from today's first option. `added` counter as today (1400ms). `flip` (every second exhibit) puts the stage on the right: `@media (min-width: 861px) { .exhibit--flip .stage { order: 2; } }`.
- [ ] Stage: `<div className="stage pat hang" ref={useSeen()} style={{ "--tilt": "-1.6deg" }}>` → `<div className={"stage__piece" + (shape === "loaf" ? " is-loaf" : "")} style={{ "--w": stageWidth(option.label) + "%" }}>` → dimension line `<div className="dim"><span>{inches} inches across</span></div>`, rendered whenever any option of the product has inches; its text keeps the last inch value while a non-inch option is selected, and the mock's `.is-loaf .dim { opacity: 0 }` hides it → the photo in `<div className="tondo">` (the mock's stage rules already morph it to a rounded rectangle under `.is-loaf`). For category Cakes use this stage markup directly with `photoFor`, not `<Frame>`. No photo: the brand placeholder from `Frame` inside the same box.
- [ ] Placard: `h3` name; `.placard__medium` = `product.blurb`; size picker only if more than one option: `.sizes` with `role="radiogroup" aria-label="Size"`, one `.size` button per option (`role="radio"`, `aria-checked`), each with a to-scale outline `.size__shape i`: for a loaf label `width 36px; height 19px; border-radius 6px`; for a label with inches a circle of `inches * 5` px (6″ = 30, 8″ = 40), clamped 22 to 44; otherwise a 30px circle. More than three options: add `style={{ gridTemplateColumns: "repeat(auto-fit, minmax(96px, 1fr))" }}`.
- [ ] `.buy`: `<span className="price" aria-live="polite"><span key={option.id} className="price__roll is-in"><Price amount={option.price}/></span></span>` (the `key` restarts the roll-in on change; skip the roll-out half, it is not worth the complexity). Button `.btn.btn--maroon` "Add to cart" → on click exactly today's `add` (`addToCart`, `flyToCart`, `setAdded`), showing `<>Added <Tick/></>` and class `is-added` while `added`. Under it: "You choose the delivery or pickup day at checkout."
- [ ] **M5 photo cross-fade:** keep one `<img>`; on option change set its opacity to 0, swap `src` after 180ms, back to 1 on `load` (skip the wait when `reducedMotion()`). If both options resolve to the same photo (owner's upload), do not fade.
- [ ] Delete the old rules: `.shelf*`, `.grid`, `.card*` (all), `.chips`, `.chip*` only if `Checkout.tsx` no longer uses `.chip` (it still does until Task 3.3: leave them), `.price`.
- [ ] Verify: Loaf, 6″, 8″ change the size, shape, dimension label and price; keyboard arrows are not required (buttons are tabbable, Space/Enter select); adding puts the right size in the cart. A product edited in the admin to have one size shows no picker. `npm run build`. Commit: `Cake exhibit with sizes to scale`

## Task 2.5: Hampers

**Files:** new `web/src/components/HamperCard.tsx`, `Shop.tsx`, `shop.css`. Mock block: `/* Hampers */`.

Every visible product **not** in Cakes renders as a `HamperCard` in `.hampers` (2 columns; add `.hampers--3 { grid-template-columns: repeat(3, minmax(0, 1fr)); }` at ≥ 1100px when there are three or more; one product: `.hampers--1 { max-width: 560px; }`). Section `id="Hampers"`, class `sec sec--hampers`, head from `copy.hampers`.

- [ ] Card markup follows the mock's `<article class="hamper">`. Frame: `const frameRef = useSeen<HTMLDivElement>()` at the top of the component, then `<Frame ref={frameRef} product={product} option={option} shape="arch" className="arch hang" style={{ "--tilt": index % 2 ? "-1.8deg" : "1.8deg" }}>` with the tag as its child: `<span className="arch__tag">{n} items inside</span>`, only if `contents` exists. Port the mock's `.arch`, `.arch img`, `.arch__tag` and `.hamper:hover .arch img` rules.
- [ ] Body: `h3` name; `p` blurb; if contents: `.hamper__inside` = first five joined by ", " + " and {n − 5} more." (if five or fewer: all of them joined by ", " and ending with a full stop, and no button); button `.link` "See all {n} items" / "Hide the list" with `aria-expanded` and `aria-controls`; the full list in `.inside` (M8). This replaces the `.peek` chips and `<details>`; it keeps the rule that the first five are visible without a tap.
- [ ] If a hamper has more than one option, show the same size picker as Task 2.4 (no shapes: omit `.size__shape`).
- [ ] `.buy` as Task 2.4.
- [ ] Remove the old bulk note paragraph from this section (it moves to Task 2.6).
- [ ] Delete the old rules: `.peek*`, `.contents*`, `.bulk-note`, `.card__buy`.
- [ ] Verify with both hampers, list open and closed, 390 and 1360. `npm run build`. Commit: `Hamper cards`

## Task 2.6: Bulk band, gift section, year-round section

**Files:** `Shop.tsx`, `shop.css`. Mock blocks: `/* Bulk band */`, `/* Gift */`, `/* All year round */`.

- [ ] **Bulk** (`.bulk.pat`): shown only when the Hampers group exists. The button is the existing `<WhatsAppUs text="Hello, I'd like to order hampers in bulk." className="btn btn--maroon">` with `<WhatsAppIcon/>`; when no number is set, `WhatsAppUs` renders a `<span>`: keep that behaviour, it will look like a disabled button (add `.wa-link--pending.btn { opacity: 0.6; }`).
- [ ] **Gift** (`.gift`): copy from spec section 10. Right side `.gift__art.pat` with `<CardNote ref={noteRef} msgRef={msgRef} className="hang" msgClassName="write" style={{ "--tilt": "-7deg" }} …>`, where `noteRef = useSeen<HTMLDivElement>()` and `msgRef = useSeen<HTMLParagraphElement>()` are two separate refs declared at the top of the component (each element gets its own `is-seen`; the `.hang.is-seen` and `.write.is-seen` rules are already in `base.css`). "Choose a gift" scrolls to `#Hampers` (or `#Cakes` if there are no hampers).
- [ ] **Year round** (`.sec--year`): only when `SHOW_YEAR_ROUND`. Three `<figure>`s from `YEAR_ROUND`. Button: `<WhatsAppUs text="Hello, I'd like to ask about your menu." className="btn btn--line">Ask on WhatsApp</WhatsAppUs>`.
- [ ] `npm run build`. Commit: `Bulk, gift and year-round sections`

## Task 2.7: Find us

**Files:** `Shop.tsx`, `shop.css`. Mock block: `/* Find us */`.

- [ ] `<section className="find pat on-dark" id="find">`. Rows built from `delivery`: Pickup = `pickupAddress` + link "Open in Google Maps" (`mapsLink(delivery.shop)`); WhatsApp = `<WhatsAppUs>` showing `showPhone(whatsapp)`; Call = `tel:` link if `phone`; Instagram = link if set. A row with no value is not rendered. `maxKm` in the paragraph = the largest `upToKm`; if there are no bands the sentence is "Collect your order from our kitchen."
- [ ] Links here are ivory with underline, each at least 44px tall (the mock's `.find__list a` rule has the padding); add `.find .wa-link { color: inherit; }`.
- [ ] `npm run build`. Commit: `Find us section`

## Task 2.8: Cart (floating button, toast, drawer, flight)

**Files:** `web/src/components/SiteHeader.tsx` (`CartFab`, `AddedToast`), `CartDrawer.tsx`, `cartFx.ts`, `web/src/styles/cart.css`. Mock block: `/* Cart: floating button, toast, drawer */`.

- [ ] **`CartFab`:** class `fab` (+ `is-on` when shown), `BagIcon`, `.count`. Same show/hide logic and aria as today.
- [ ] **`AddedToast`:** class `toast` (+ `is-on`), text "Added **{lastAdded.text}**", button "View cart". Same logic as today.
- [ ] **`CartDrawer`:** mock `.scrim`, `.drawer`, `.drawer__head.pat.on-dark` (h3 "Your cart", round `.x` close button), empty state `.drawer__empty` (`Logomark`, "Your cart is empty.", "Keep browsing"), `.drawer__lines` of `.line` (round 64px thumbnail: `<Frame product={l.product} option={l.option} shape="thumb" alt=""/>` with `.line .frame { width: 64px; }` replacing the mock's `.line img` rule; name; option label if more than one option; `QtyStepper`; line total), `.drawer__foot` (Subtotal, today's delivery note, `.btn--maroon.btn--block` "Checkout"). Each line gets `style={{ "--i": index }}` for M7. `QtyStepper` keeps its props and aria; its buttons are 44×44.
  State classes: the mock uses `is-on` where the app used `is-open`; use the mock's.
- [ ] **`cartFx.ts`:** signature becomes `flyToCart(from: HTMLElement, photo?: string)`. Port `fly()` and `bump()` from `mock/src/app.js`: a 54px round `<img class="fly">` (or, with no photo, a 54px maroon disc) animated with the mock's four keyframes over 780ms to the centre of `.fab`, then removed, then `.fab` and `.cart-btn .count` get `is-bump`. With `reducedMotion()` or no `Element.animate`: bump only. Callers (`Exhibit`, `HamperCard`) pass `photoFor(product, option)`.
- [ ] Delete the old rules: `.cart-fab*`, `.is-bumped`, `@keyframes cart-bump`, `.fly-x`, `.fly-dot`, `.add-btn` rule, `.toast*` (all, both places), `.scrim*`, `.drawer*`, `.line*`, `.qty*`, `.sum-row*` only if no other `.tsx` uses `sum-row` (the admin does until Stage 4: leave them), and the reduced-motion block that names `.cart-fab` and `.toast`. Remember the toast: the old `.toast` hid itself with `opacity: 0`; if the new toast never appears, an old rule is still there.
- [ ] Verify: add from cake and hamper at 390 and 1360; the photo lands on the floating cart; count is right; toast "View cart" opens the drawer; Escape, scrim and × close it; changing route closes it; quantity to 0 removes the line. `npm run build`. Commit: `Cart in the new look`

## Task 2.9: Clean up the shop

**Files:** `Shop.tsx`, delete `web/src/components/Art.tsx`.

- [ ] `Shop.tsx` is now only: group products, `Hero`, steps, Cakes section of `Exhibit`s, Hampers section of `HamperCard`s, bulk, gift, year-round, find. Keep the empty state: when there are no visible products show, in a `.sec.wrap`, "Nothing on the shelf right now. Check back soon." and hide bulk and gift.
- [ ] Replace remaining `ProductArt` uses elsewhere (`AdminProducts.tsx`) with `<Frame product={p} shape="thumb" alt="" className="admin-product__art"/>` (and `editor__art` in the editor) for now (Stage 4 styles them), then delete `Art.tsx`. Remove `art` handling only from components; leave the `art` field in `data.ts` types untouched.
- [ ] `npm run shots`. All overflow lines 0, no console errors. `npm run build`. Commit: `Shop page assembled`

**Stop. Gate 2 (`review-gates.md`).**
