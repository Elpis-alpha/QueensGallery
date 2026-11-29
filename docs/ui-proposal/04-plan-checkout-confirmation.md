# Stage 3: Checkout and confirmation

Needs Gate 2 passed. Reference: mock tabs **Checkout** and **Order confirmed**; `mock/src/styles.css` blocks `/* Checkout */` and `/* Confirmation */`. CSS goes in `web/src/styles/checkout.css`.

**The rule for `Checkout.tsx`:** change only JSX, class names and the few strings listed here. The file has two `return (` statements: the early one for an empty cart (its JSX may change) and the main one after `const hasErrors = …`. Everything that is not JSX above the main `return (` (state, `validate`, `submit`, `pay`, `a11y`, `err`, the date helpers) stays byte for byte. Every `id`, `aria-*`, `autoComplete`, `inputMode`, `placeholder` and error string stays. **Every task ends with "Delete the old rules"** (Stage 1).

---

## Task 3.1: Checkout frame, fields and summary

**Files:** `web/src/pages/Checkout.tsx`, `checkout.css`.

- [ ] **Page head:** `<main className="wrap page">` → `.page__head` with `<Link to="/" className="link small">Continue shopping</Link>` (no arrow) and `<h1 className="page__title">Checkout</h1>`; `.page__title { font-size: clamp(2.3rem, 1.6rem + 3vw, 3.6rem); }`. Empty-cart state: same head, "Your cart is empty." and `.btn.btn--maroon` "Back to the shop".
- [ ] **Panels:** keep `<fieldset className="panel">` and `<legend>`. The mock uses `<section>` and `.panel__title`; fieldsets need their own rules, so add:

```css
fieldset.panel { display: block; margin: 0; min-width: 0; }
fieldset.panel > * + * { margin-top: 1.1rem; }
fieldset.panel > legend { float: left; width: 100%; padding: 0; display: flex; align-items: baseline; gap: 0.75rem;
  font-family: var(--display); font-size: clamp(1.55rem, 1.3rem + 0.9vw, 2rem); line-height: 1.04; }
fieldset.panel > legend + * { clear: both; }
fieldset.panel > legend span { font-size: 1.5rem; color: var(--teal); }
```

  Legends read `<span>1</span>Your details`, `<span>2</span>Is this a gift?`, `<span>3</span>Delivery` (or "Pickup" is **not** used: the legend stays "Delivery" as today). The numbers are a real sequence.
- [ ] **Fields:** `.field`, `.grid2` and `.check` are already in `base.css` (Stage 1). Existing markup is `div.field > label + input + small.field-error`; that works with the mock's rules. Errors: `.field-error { color: var(--danger); font-weight: 600; }` and `.field [aria-invalid="true"] { border-color: var(--danger); animation: shake 0.4s; }` (M13; this replaces the mock's `.is-bad`). Add `.field, .field input, .field textarea { scroll-margin-top: 96px; }` (errors must not hide under the sticky header). Checkbox rows: the mock's `.check` is already 44px tall.
- [ ] **Summary:** `<aside className="summary" aria-label="Order summary">`, h3 "Your order" (was "Order summary"), lines as `li` with a 44px round thumbnail (`<Frame product={l.product} option={l.option} shape="thumb" alt=""/>`, with `.summary li .frame { width: 44px; }` replacing the mock's `.summary li img` rule), text, amount; `.rule`; rows; error paragraphs unchanged in logic, class `field-error small`; button `.btn.btn--maroon.btn--block` "Pay {naira(total)}"; `.trust` with `LockIcon`; `.methods`; help line. Sticky `top: 84px` (below the sticky header) at ≥ 921px.
- [ ] Delete the old rules: `.page`, `.back*`, `legend*`, `.checkout*`, `.summary-lines*`, `.pay-trust`, `.pay-methods*`, `.pay-help`, `.error`.
- [ ] `npm run build`. Commit: `Checkout frame, fields and summary`

## Task 3.2: Gift, card preview, switches

**Files:** `Checkout.tsx`, `checkout.css`.

- [ ] **Switches (M11):** both `.toggle` blocks become `<div className="seg" data-on={f.isGift ? "1" : "0"}>` (and `data-on={isDelivery ? "0" : "1"}`), buttons unchanged apart from dropping the `is-on` class (the mock styles `aria-pressed="true"`). Button text unchanged from today.
- [ ] **Opening fields:** keep the conditional rendering (`{f.isGift && …}`, `{isDelivery ? … : …}`) so hidden inputs never exist. Wrap each conditional block in `<div className="open">` with a `key`, so the animation replays when the branch changes (`key="gift"` for the gift fields; `key={f.fulfilment}` for the delivery or pickup block):

```css
.open { display: grid; grid-template-rows: 1fr; animation: open 0.5s var(--ease-out); }
/* The padding and negative margin leave room for focus rings and the error shake inside the clipped box. */
.open > div { min-height: 0; overflow: hidden; display: grid; gap: 1.1rem; padding: 6px; margin: -6px; }
@keyframes open { from { grid-template-rows: 0fr; opacity: 0; } }
```

  with one inner `<div>` holding the fields. Closing is instant; that is fine. (The mock's `.reveal` keeps closed fields in the page; do not copy that.)
- [ ] **Card message (M12):** `.cardwrite` = the existing textarea field on the left, `<CardNote aria-hidden={true} message={f.cardMessage.trim() || "Your message appears here."} foot="How your card will read"/>` on the right (below it under 640px). Counter text becomes `{n} characters left`, or `1 character left` when n is 1 (n = `CARD_LIMIT - f.cardMessage.length`). Placeholder = `copy.cardPlaceholder`. `CardNote` already shrinks the text for long messages (`note--long`); check that 200 characters fit at 390 wide.
- [ ] Delete the old rules: `.toggle*`, `.field__hint`.
- [ ] `npm run build`. Commit: `Gift switch and live card preview`

## Task 3.3: Delivery, map, dates, payment step

**Files:** `Checkout.tsx`, `checkout.css`, and **colour values only** in `web/src/components/GoogleMap.tsx` and `OsmMap.tsx`.

- [ ] **Map box:** write `.map { height: 320px; position: relative; z-index: 0; isolation: isolate; border-radius: 16px; border: 1px solid var(--line); background: #efe6da; }` and `280px` under 640px (the `position`, `z-index` and `isolation` keep the map's own layers under the sticky header and the drawer; do not drop them). Do **not** copy these mock rules, which belong to its fake map drawing: `.map` (its `aspect-ratio` and `overflow`), `.map svg`, `.map__note`, `.pin-drop`, `.route`, `@keyframes route`.
- [ ] **Pins:** `.map-pin` keeps its shape rules from `styles.css` (move them into `checkout.css`); colours: customer pin `background: var(--maroon)`, shop pin `var(--teal)`, border `2px solid var(--paper)`, label text `var(--ivory)`. Radius circle: in `GoogleMap.tsx` and `OsmMap.tsx` replace `#7a1f2b` with `#532029` (four places). Nothing else in those files changes.
- [ ] **Pin drop (part of M11):** the pin is drawn rotated (`transform: rotate(-45deg)`), so the keyframes must keep that rotation: `.map-pin--you { animation: pin-drop 0.6s var(--ease-spring); } @keyframes pin-drop { from { transform: translateY(-70px) rotate(-45deg) scale(0.6); opacity: 0; } }`. It applies to the inner `.map-pin` element only, never to the marker's positioned wrapper. If the pin visibly jumps or lags when dragged, remove the animation and say so in the commit.
- [ ] **Place search:** `.place-search input` like `.field input`; list `border-radius: 12px; border: 1px solid var(--line); background: var(--paper); box-shadow: 0 18px 30px -18px rgba(58, 17, 25, 0.5);` rows 44px min height, active/hover `background: rgba(83, 32, 41, 0.06)`.
- [ ] **Status under the map:** in range → `<span className="chip-ok">` with `<Tick/>` and today's text; out of range → `<span className="chip-bad">` (`background: #f8dcd8; color: var(--danger);` same shape). Both chips replace `.map-status`; port `.chip-ok` and `.mapbar` (class `map-bar` becomes `mapbar`) from the mock. "Use my current location" → `.btn.btn--line.btn--sm`. The out-of-range actions keep their text; buttons use `.btn--line.btn--sm`.
- [ ] **Pickup note:** `.pickup-note { background: var(--mint); color: var(--teal-deep); border-radius: 14px; padding: 0.9rem 1.1rem; }`; its label "Pickup from" is `<b>` on its own line, not an uppercase eyebrow.
- [ ] **Dates:** `.day-chips` → `.days`, each button `.day` with `<b>` day name and `<span>` date; `aria-checked` unchanged. The `<input type="date">` gets the `.field input` look and `max-width: 260px`.
- [ ] **Payment step (demo modal):** `.modal` scrim `rgba(43, 18, 23, 0.5)`; `.modal__box { background: var(--paper); border-radius: var(--r-panel); padding: 28px; width: min(440px, 100%); animation: pop 0.3s var(--ease-out); }` `@keyframes pop { from { transform: scale(0.96); opacity: 0; } }`. Content: "Demo payment" as `p.small.muted`; total as `<h2><Price amount={total}/></h2>`; text unchanged; buttons `.btn--line` "Cancel" and `.btn--maroon`; under 640px the buttons stack full width, primary first.
- [ ] Delete the old rules: `.map*` (after moving the pin shape rules `.map-pin`, `.map-pin span`, `.map-pin--shop`, `.map-pin-anchor`, `.map-picker`, `.map-help`, `.map-coords` into `checkout.css` with token colours), `.place-search*`, `.pickup-note*`, `.day-chips*`, `.date-field*`, `.out-of-range` (re-home its flex layout), `.chips`, `.chip*`, `.modal*` (the admin editor uses `.modal__box--wide`: re-home it as `.modal__box--wide { width: min(760px, 100%); }`), `.eyebrow`.
- [ ] Verify the whole flow at 390 and 1360 with Google Maps (if `.env.local` has a key) and without (rename `.env.local` temporarily): place a pin, in range and out of range, pickup, gift on and off, surprise box, each date chip, "Other date", submit with every field empty (all errors show, page scrolls to the first), pay. `npm run build`. Commit: `Delivery, map and payment step in the new look`

## Task 3.4: Confirmation

**Files:** `web/src/pages/Confirmation.tsx`, `checkout.css`.

- [ ] Follow the mock's `#v-confirmed` markup. `<main>` → `<section className="thanks pat on-dark">`: script "Paid and confirmed", `<h1>Thank you, {first name}.</h1>`, today's lead sentence (unchanged, including the email and phone). Seal: copy the mock's `.seal` SVG; give the `<path>` an id from `useId()` (call `useId()` at the very top of `Confirmation`, **before** the `if (!order)` early return: hooks cannot follow a return) and reference it in `textPath` (`href={"#" + id}`); `.seal .mark` becomes `.seal .brand-svg { width: 44%; }`; ring text from spec section 10; `<Logomark className="mark"/>`; the seal is `aria-hidden`.
- [ ] `.receipt`: left `.ticket`: "Order number" + `order.ref`; lines as `<ul className="ticket__lines">` with the same rules as `.summary ul` / `.summary li` (copy them under the new selector; do not copy the mock's inline-style hack), each with a thumbnail `<Frame product={products.find((p) => p.id === i.productId)} shape="thumb" alt=""/>` (an unknown product gives the brand placeholder); `.rule`; a "Delivery ({km} km)" or "Pickup" row with fee or "Free"; `.row--total` "Paid"; `.facts` exactly as today (delivery or pickup with the Maps link, without the ↗ character; the recipient row's label becomes "Gift for"); buttons "Back to the shop" (`.btn--maroon`) and the existing `WhatsAppUs` with class `btn btn--line` and text "WhatsApp us about this order". The card message moves out of `.facts`.
- [ ] Right `.side`: if `order.cardMessage`, `<CardNote message foot="The card in the box"/>`; then `.panel` "What happens next" as `<ol className="next">` with three `li`: (1) class `is-done`, `<i><Tick/></i>`, **Paid** / "We have your order."; (2) `<i>2</i>` **We bake and pack it fresh** / "We bake and pack your order fresh."; (3) `<i>3</i>` **Out for delivery** or **Ready to collect** / today's second sentence (the one that says who gets called). Each `li` has `style={{ "--i": n }}`. Today's third step (the WhatsApp line) is covered by the button and is dropped from the list.
- [ ] **M14:** seal `animation: stamp 0.7s cubic-bezier(0.3, 1.6, 0.5, 1) 0.35s backwards`; `.next li::before` grow animation; `rise` on the title lines, ticket, note and panel as in the mock. Selectors drop the `.view.is-on` prefix.
- [ ] "Order not found": `.wrap.page` with h1 and `.btn--maroon`.
- [ ] Delete the old rules: `.confirm*`, `.next-steps*`, `.lead`.
- [ ] Verify with QG-24817 (delivery, gift, card), QG-24803 (pickup, no card: the side column holds only the steps panel) and QG-24779 (delivery, card, not a gift: no "Gift for" row), at 390 and 1360. `npm run build`. Commit: `Confirmation page`

## Task 3.5: Screens check

- [ ] `npm run shots`; overflow 0 everywhere, no console errors. Commit any fixes: `Checkout and confirmation fixes`

**Stop. Gate 3 (`review-gates.md`).**
