# Design spec

Read `README.md` first. Open `mock/index.html` beside this file: every statement here can be seen there.

## 1. The idea

The business is called Queens Gallery and its line is "An edible masterpiece". So the shop is a **gallery wall**:

- **Food hangs in soft frames.** Round cakes sit in a circle (a "tondo"), loaves in a rounded rectangle, hampers in an arch.
- **Words sit on crisp wall labels.** Square-cornered ivory cards with a fine shadow, like the label beside a painting.
- **Her pattern is the wall.** The double-l pattern from her deck, always tone on tone and quiet.
- **One bright colour, yellow, is light.** It marks the one thing to press or notice on a dark wall.

Soft round frames against square labels is the whole visual contrast. Keep it: do not round the labels, do not square the frames.

Christmas is a **season layer**, not the design. Her maroon and teal already read as Christmas; the layer adds the script title, the season bar, the Christmas copy and a few strokes of the pattern that glow yellow. In January the layer comes off (section 9) and the site still looks finished.

## 2. Ease of use (overrides everything below)

1. **A first-time visitor on a phone sees what is sold, the price and how to buy without learning anything.** On a 390×844 screen the hero's "Shop cakes" and "Shop hampers" buttons are fully visible without scrolling. Check this at Gate 2.
2. **Nothing needed is hidden.** Prices, sizes, the first five hamper items and "Add to cart" are visible at rest. No content waits at `opacity: 0` for a scroll observer. Hover only ever adds polish.
3. **Every tap answers at once.** State changes (selected size, cart count, switch position) happen on the tap; the animation follows. No animation delays a navigation by more than 250ms. Nothing blocks input while it animates.
4. **Touch targets are at least 44×44px.** Buttons 50px high (44px for the small kind). Text inputs are at least 16px font size (iOS zooms otherwise) and 48px high.
5. **Text contrast is at least 4.5:1** (3:1 for text 24px and up, and for input borders). The pairs in section 3 are checked; do not introduce new pairs.
6. **The sticky header keeps the cart one tap away** on the shop. The floating cart, toast and "Added" state stay exactly as they behave today.
7. **Forms keep every existing help text and error message**, shown under the field, all at once.
8. **Fast on a weak phone.** Photos are WebP, long edge at most 1000px and under 300 KB each, lazy below the fold; fonts use `font-display: swap`; no animation library; the scroll effect is one `transform` per frame.
9. **Works without motion and without the fancy bits.** With reduced motion on, or if an animation API is missing, everything simply appears and works.
10. **Plain words.** Buttons say what happens. No gallery jargon in the interface: the wall-label idea is visual only. It is "Add to cart", never "Acquire".

## 3. Colour

Her six brand colours, each with one job. Tokens live in `web/src/styles/tokens.css` (Stage 1) and are copied from the `:root` block of `mock/src/styles.css`.

| Token | Hex | Job |
| --- | --- | --- |
| `--maroon` | `#532029` | Walls (hero, footer, cart header, admin bar), primary buttons, prices, selected state |
| `--maroon-deep` | `#3a1119` | Hover on maroon, deepest shadow tint |
| `--ivory` | `#fdf4eb` | The page |
| `--paper` | `#fffaf4` | Wall labels, panels, alternate bands |
| `--teal` | `#386150` | The cake stage, "Find us", season bar, success, focus ring, step numerals |
| `--teal-deep` | `#274739` | Text on mint |
| `--yellow` | `#fffd98` | Light: script title, the main button on dark, selected dot, tags, the seal, "Paid" |
| `--lavender` | `#cba6d9` | Bulk-order band, "Out for delivery" |
| `--mint` | `#caf7e2` | Gift panel, "in range" chip, "Delivered / Collected" |
| `--ink` | `#2b1217` | Body text (a maroon-black, never `#000`) |
| `--muted` | `#76595d` | Secondary text |
| `--line` / `--line-strong` | maroon at 16% / 55% | Hairlines / borders of things you tap or type in (55% is 3.4:1 on white; do not go lower) |
| `--danger` | `#a3261b` | Errors only |

Allowed text pairs: ink or maroon on ivory, paper, yellow, lavender, mint; ivory or yellow on maroon and teal; muted on ivory and paper only; teal-deep on mint. Never yellow text on a light ground. Never lavender or mint as text.

Her deck lists "Mint Glow" with the maroon hex by mistake; `#caf7e2` is taken from her pattern file.

## 4. Type

| Role | Face | Use |
| --- | --- | --- |
| Display | **Raffin** 400 (`web/src/assets/fonts/Raffin-Regular.woff2`) | h1 to h4, prices, step numerals, order numbers, admin figures |
| Text | **Aileron** 400 / 600 / 700 (`@fontsource/aileron`) | Everything read or tapped |
| Script | **Lavishly Yours** 400 (`@fontsource/lavishly-yours`) | Only three places: the season title in the hero, "An edible masterpiece." in the footer, and card messages. Nowhere else. |
| Symbols | **Inter** 400 / 600 / 700 (`@fontsource/inter`), limited by `unicode-range` | Only ₦ ″ − × |

Scale (copy from the mock): h1 `clamp(2.6rem, 1.5rem + 5vw, 5.1rem)`, h2 `clamp(2.05rem, 1.4rem + 2.7vw, 3.3rem)`, h3 `clamp(1.55rem, 1.3rem + 0.9vw, 2rem)`, body `1.0625rem/1.55`, small `0.875rem`. Headings: `line-height: 1.04`, `letter-spacing: -0.012em`, `text-wrap: balance`, weight 400.

### Naira and inch marks

Raffin and Aileron contain neither `₦` (U+20A6) nor `″` (U+2033). Without a plan the browser picks a random system font for them, different on every phone.

- Stage 1 loads Inter restricted to `unicode-range: U+20A6, U+2033, U+2212, U+00D7` and puts it first in both font stacks, so those four characters always come from Inter and match each other. The tick (✓) is in none of the fonts: it is always the `<Tick/>` icon, never a typed character.
- Large Raffin prices use the `<Price>` component, which wraps the sign: `<span class="naira">₦</span>28,000`. `.naira` is Aileron/Inter 600 at `0.62em`, raised `0.36em`. This is deliberate: a small raised sign beside serif figures.
- In body text (`₦1,000 to ₦3,500`, `8″ round`) nothing special is needed.
- Never put `″` in a Raffin heading. Headings say "8 inch" if they must.

## 5. The pattern

One tile (`web/src/assets/brand/pattern-tile.svg`, 57 × 76.2px), cut from her file. It is always painted through a CSS mask so the colour is a token:

```css
.pat { position: relative; isolation: isolate; }
.pat::before { content: ""; position: absolute; inset: 0; z-index: -1; pointer-events: none;
  background: var(--pat, rgba(253, 244, 235, 0.07));
  -webkit-mask: var(--tile) 0 0 / 57px 76.2px; mask: var(--tile) 0 0 / 57px 76.2px; }
```

`--pat` per ground: on maroon `rgba(253,244,235,.07)`; on teal `rgba(202,247,226,.08)` (stage: `.10`); on lavender `rgba(83,32,41,.06)`; on mint `rgba(56,97,80,.07)`. Never stronger. Never on ivory or paper. Never behind body text on a light ground. The tile is never scaled.

## 6. Components

Each maps to classes in `mock/src/styles.css`. Port the CSS as is.

| Component | Mock classes | Notes |
| --- | --- | --- |
| Button | `.btn`, `--maroon`, `--yellow`, `--line`, `--line-light`, `--sm`, `--block` | Pill, 50px. `--yellow` only on dark grounds. `--maroon` is the one primary action per view. |
| Text link button | `.link` | Underlined, maroon, 600. |
| Wall label | `.label`, `.ticket`, `.summary` | Radius 4px, `--shadow-label`. Used for: hero mini label, order summary, confirmation ticket. |
| Panel | `.panel` | Radius 22px, 1px line, no shadow. Used for form groups and admin blocks. |
| Tondo | `.tondo` | Circle photo. In the hero and stage it has an ivory ring (`box-shadow` spread); in lists a 1px line. |
| Arch | `.arch` | `border-radius: 999px 999px 22px 22px`, ratio 4 / 4.6, with `.arch__tag` (yellow pill, "16 items inside"). |
| Stage | `.stage`, `.stage__piece`, `.dim` | Teal patterned square holding the selected cake drawn to scale, with a yellow dimension line. |
| Size picker | `.sizes`, `.size`, `.size__shape` | Three radio buttons with a to-scale outline, name, price. Selected = maroon fill, yellow shape. |
| Price | `.price`, `.price__roll`, `.naira` | Raffin, maroon. Rolls when the size changes. |
| Segmented switch | `.seg` | Two options, a maroon thumb slides. Replaces today's `.toggle`. |
| Day chip | `.day` | Replaces today's `.chip` in the date picker. |
| Card note | `.note`, `.note__msg`, `.note__foot` | Paper card, script message, logomark. Hero gift section, checkout preview, confirmation, admin order. |
| Status pill | `.pill`, `--paid`, `--out`, `--ready`, `--done`, `--off` | Dot plus label. Paid yellow, Out for delivery lavender, Ready for pickup pink `#f6dfe4`, Delivered and Collected mint, Cancelled grey `#ece3dc`. "Live" uses `--done`, "Hidden" uses `--off`. |
| Seal | `.seal` | Yellow disc, ring text, logomark. Confirmation only. |
| Season bar | `.season` | Teal strip above the header. |
| Cart | `.fab`, `.toast`, `.drawer`, `.line`, `.qty` | Same behaviour as today, new look. |

Radius by role: frames are circles, arches, or 26px for the loaf; panels 22px; the map and phone order cards 16px; inputs 12px; size and day chips, and small tinted notes, 10 to 14px as in the mock; buttons and pills 999px; wall labels 4px; the card note and payment-method tags 6px. Take each value from the mock; do not introduce a new one.

Shadows: only `--shadow-label` (labels), `--shadow-frame` (hero tondo), the button and floating-cart shadows in the mock, and the drawer shadow. Panels and cards have no shadow.

## 7. Photos

- Frame is chosen by rule, not per product (`frameFor` in Stage 1): an option whose label contains "loaf" gets the rounded rectangle (4:3); other Cakes get the tondo (1:1); Hampers get the arch (4:4.6).
- A product's own uploaded photo (`product.image`) always wins. Stand-ins from `web/src/assets/photos/` are used only when there is none. With neither (a new product made in the admin), show the brand placeholder: a maroon patterned frame with the ivory logomark centred at 40% width.
- All photos `object-fit: cover`, centred.
- The existing SVG drawings in `components/Art.tsx` are deleted in Stage 2.

Photo guide to send the owner (plain words, for the user to pass on): shoot each cake from directly above, on a plain light or wooden surface, in daylight near a window, cake centred with a little space around it, phone held level, no flash. Shoot each hamper straight on, whole hamper in frame with space above the bow, plain wall behind. One photo per size of cake.

## 8. Motion

All easings and durations come from the mock. `--ease-out: cubic-bezier(0.22, 1, 0.36, 1)`; `--ease-spring: cubic-bezier(0.3, 1.45, 0.5, 1)`.

| # | Moment | What moves | Timing | Where in mock |
| --- | --- | --- | --- | --- |
| M1 | Shop page first load | Hero lines rise 26px and fade in, staggered 90ms; the hero cake scales from 0.82 and turns from -28° | 0.9s each; cake 1.3s | `.rise`, `@keyframes rise`, `arrive` |
| M2 | Scrolling the shop | The hero cake photo turns `scrollY × 0.07` degrees inside its fixed ring | per frame, rAF-throttled | `app.js` "the cake turns" |
| M3 | Christmas lights | Up to 12 strokes of the hero pattern pulse in yellow, placed only where there is no text | 3.6 to 6.6s loops, random phase | `.lit`, `lights()` |
| M4 | A frame scrolls into view | It starts tilted (`--tilt`, between -2.4° and 1.8°) and straightens once | 0.9s spring | `.hang`, `.is-seen` |
| M5 | Size change | Cake resizes to scale (width spring 0.7s); loaf morphs circle to rounded rectangle (0.6s); photo cross-fades (0.35s); the new price rolls in from below (0.38s; the mock also rolls the old one out, the app does not need to); selected chip fills | as listed | `.stage__piece`, `.price__roll` |
| M6 | Add to cart | Button turns teal, reads "Added" with a tick icon for 1.4s (today's timing); a 54px round photo of the product arcs to the floating cart (780ms); cart and count bump; toast springs up | as listed | `fly()`, `.is-bump`, `.toast` |
| M7 | Cart drawer | Slides in 0.5s; lines slide in from the right, staggered 60ms; close button turns 90° on hover | as listed | `.drawer`, `@keyframes line-in` |
| M8 | Hamper contents | List height opens with `grid-template-rows: 0fr → 1fr` | 0.5s | `.inside` |
| M9 | Hover (pointer devices only) | Hamper and year-round photos zoom to 1.04 to 1.06; header links draw an underline; mini label lifts 3px | 0.3 to 0.9s | `:hover` rules |
| M10 | Gift card on the shop | The script message is revealed left to right, once, when it scrolls into view | 2.2s | `.write` |
| M11 | Checkout switches | The maroon thumb slides with a spring; dependent fields open with the M8 technique | 0.45s / 0.5s | `.seg`, `.reveal` |
| M12 | Card preview | The preview card shows the message in script as the buyer types | instant | `syncMsg` |
| M13 | Field error | The field shakes once and its border turns red | 0.4s | `@keyframes shake` (the app triggers it from `[aria-invalid="true"]`, Task 3.1) |
| M14 | Confirmation | Title lines rise (M1); the yellow seal stamps in from 2.2× and -40°; the "what happens next" line grows downward step by step | seal 0.7s after 0.35s; line 0.6s per step | `.seal`, `@keyframes stamp`, `grow` |
| M15 | Route change | The new page fades in and rises 14px. (The mock uses the View Transitions API between its tabs; the app uses a plain CSS animation on `<main>`, Task 5.1.) | 0.45s | `@keyframes vt-in` |
| M16 | Press | Every button scales to 0.97 while pressed | 0.15s | `.btn:active` |

Rules: M2, M3 and M4 are the only motion not caused by the user, and each is slow and small. Do not add entrance animations to sections, cards or text beyond M1, M4 and M14. Under `prefers-reduced-motion: reduce` everything is off: M2 and M6's flight are skipped in JS, M4 frames sit straight, M10 text is fully shown, M3 strokes sit at 35% opacity without pulsing.

## 9. The season layer

`web/src/season.ts` (Stage 1) holds everything seasonal in one object. Turning the season off (`SEASON_ON = false`) must leave a complete brand site: no season bar, no lights, hero script line reads the brand line, and section copy falls back to the non-seasonal strings.

| Seasonal thing | Christmas value | Off-season fallback |
| --- | --- | --- |
| Season bar | "Christmas orders close **{deadline}**" and "Delivery across Ile-Ife, or free pickup" | Bar shows only the second line |
| Hero script line | "Christmas with Queensgallery" | "Queensgallery, Ile-Ife" |
| Hero h1 | "An edible masterpiece for your table." | same |
| Hero lead | "Rich fruity Christmas cakes and generous hampers, baked to order in Ile-Ife and delivered to your door or theirs." | "Cakes, hampers, breakfasts and small chops, baked to order in Ile-Ife and delivered to your door or theirs." |
| Lights (M3) | on | off |
| Cakes heading and line | "The Christmas cake" / "One recipe, three sizes, baked the week you order." | "Cakes" / "Baked the week you order." |
| Hampers heading and line | "Hampers, packed for giving" / "A Christmas pantry with our fruit cake at its heart, wrapped and finished with a bow." | "Hampers, packed for giving" / "Wrapped and finished with a bow." |
| Card placeholder | "Merry Christmas! With love from…" | "With love from…" |

## 10. Copy deck

Use these strings exactly. Strings not listed here stay as they are in the code today.

- Steps: "**Choose** a cake or hamper" / "**Pay securely** by card, transfer or OPay" / "**We bake and deliver** on the day you pick".
- Hero facts: "Order by" {deadline}; "Delivery in Ife" {fee range, as "₦1,000 to ₦3,500"}; "Pickup" "Free". If orders are closed the first fact reads "Orders closed" {deadline}.
- Hero mini label: product name, then "{option labels joined with commas and a final 'or'}, from {lowest price}".
- Cake placard line: the product's `blurb` from data. Under the button: "You choose the delivery or pickup day at checkout."
- Hamper peek: first five contents joined with commas, then " and {n} more." Button: "See all {n} items" / "Hide the list". Tag: "{n} items inside".
- Bulk band: "Ordering five or more for your office, church or department?" Button: "WhatsApp us for bulk orders".
- Gift section: "Sending it to someone?" line break "We write the card." Body: "Tell us who it is for and what to say. We deliver it to their door. If it is a surprise, we call you to arrange it, not them." Button: "Choose a gift" (scrolls to hampers). Card: "Merry Christmas, Mummy. With love from all of us in Lagos." Foot: "Your message, on a card in the box".
- Year round: "In the kitchen all year" / "Breakfasts, small chops, cakes and desserts. These are not in the online shop yet, so order them on WhatsApp." Tiles: "Breakfasts" "Fresh in the morning"; "Small chops" "For parties and meetings"; "Cakes and desserts" "Made to order". Button: "Ask on WhatsApp".
- Find us: "Find us in Ile-Ife" / "Collect your order from our kitchen, or have it delivered within {maxKm} km. We bake to order, so tell us your day at checkout." Rows: Pickup, WhatsApp, Call (if set), Instagram.
- Footer: script "An edible masterpiece."; base line "Queens Gallery, Ile-Ife. Baked to order." and, while `SHOW_STAND_IN_CREDIT` is true (`photos.ts`), "Photos are stand-ins from Unsplash."
- Cart: "Your cart"; empty: "Your cart is empty." / "Keep browsing"; foot note unchanged from today (the mock's wording differs slightly; today's stays).
- Checkout: page title "Checkout"; panels "Your details", "Is this a gift?", "Delivery"; summary title "Your order"; preview foot "How your card will read"; empty preview "Your message appears here."; counter "{n} characters left" ("1 character left").
- Confirmation: script "Paid and confirmed"; h1 "Thank you, {first name}."; lead unchanged from today; ticket label "Order number"; recipient row label "Gift for"; card foot "The card in the box"; "What happens next" steps keep today's wording, with titles "Paid", "We bake and pack it fresh", then "Out for delivery" or "Ready to collect".
- Seal ring text: "PAID · QUEENS GALLERY · ILE-IFE · PAID · BAKED TO ORDER ·" (a stamp is the one place capitals and dots are right).

## 11. Do not

- Add gradients, glass blur, drop shadows on panels, emoji, icons from a library, or a second accent colour.
- Use the script face outside its three places, or Raffin for body text, or bold Raffin.
- Put the pattern on ivory, or make it louder.
- Add scroll-triggered fades, parallax, cursor effects, loaders or skeletons.
- Add a dark mode.
- Show real brand logos in any drawing or placeholder.
