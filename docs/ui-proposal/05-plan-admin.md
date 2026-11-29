# Stage 4: The owner's pages

Needs Gate 3 passed. Reference: mock tab **Your orders page** and `mock/src/styles.css` block `/* Admin */`. CSS goes in `web/src/styles/admin.css`.

The owner uses these pages on her phone in the middle of a Christmas rush. They must be **calm, dense and obvious**: no pattern behind content, no motion beyond button presses and M15, no script font except a customer's card message. Only the mock's Orders screen was drawn; Products and Settings are built from the same parts by the rules below, with no new visual ideas.

No logic changes anywhere in `pages/admin/`. **Every task ends with "Delete the old rules"** (Stage 1).

---

## Task 4.1: Sign-in and admin bar

**Files:** `web/src/pages/admin/AdminLayout.tsx`, `admin.css`.

- [ ] **`AdminLogin`:** full-height `main.admin-login.pat.on-dark` (`min-height: 100dvh; background: var(--maroon); display: grid; place-items: center; padding: 16px;`). The form is a wall label: `.label.admin-login__box { width: min(400px, 100%); padding: 28px; display: grid; gap: 1.1rem; }`. Top: `<WordmarkStacked/>` in maroon, centred (`.admin-login__box .brand-svg { width: 150px; margin-inline: auto; color: var(--maroon); }`), with "Shop admin" under it as `p.small.muted`. Fields use `.field`. Button `.btn--maroon.btn--block` "Sign in". Link "Back to the shop" as `.link.small`, centred, no arrow.
- [ ] **`AdminLayout`:** mock `.adminbar.on-dark`: `<Logomark/>` (`.adminbar__logo .brand-svg { width: 30px; }` replaces the mock's `.adminbar__logo svg` rule) + "Shop admin" in Raffin; nav links as pills (`NavLink` adds `active`; style `.adminbar nav a.active` like the mock's `.is-on`); the count badge `.count`; "View shop" loses its ↗ sign; right side: "Reset demo" and "Sign out" as text buttons in `rgba(253, 244, 235, 0.75)`, 44px tall. The bar stays sticky (`position: sticky; top: 0; z-index: 20;`). Under 640px the nav wraps to its own row (as today). Main area: replace `<div className="wrap admin__main"><Outlet /></div>` with `<main key={pathname} className="wrap page"><Outlet /></main>` where `pathname` comes from `useLocation()`; the key makes the page-change animation (Task 5.1) replay between admin pages.
- [ ] Delete the old rules: `.admin-login*`, `.admin`, `.admin__bar*`, `.admin__nav*`, `.admin__actions*`, `.admin__main`, `.brand*`, the old `.pill`.
- [ ] `npm run build`. Commit: `Admin sign-in and bar`

## Task 4.2: Orders list and order detail

**Files:** `web/src/pages/admin/AdminOrders.tsx`, `admin.css`.

- [ ] **List:** h1 `.page__title` "Orders"; `.stats` of four `.stat` (label `span`, figure `b`; money figures use `<Price>`); `.tabs` of `.tab` (count in `<i>`; selected `is-on`); table in `.tablewrap` (class `orders` removed from the `<table>`; the mock styles bare `table`, `th`, `td` inside `.tablewrap`: scope them as `.tablewrap table`, `.tablewrap th`, `.tablewrap td`, `.tablewrap tbody tr`) with today's columns and row click; right-aligned cells use `className="r num"` (replace the old `className="num"` on the Total `th` and `td`); phone cards `ul.ocards > li > Link.ocard` with the mock's inner markup. "No orders here." in a `.panel`.
- [ ] **Status pills:** change `statusClass` to return the mock's classes: Paid → `pill pill--paid`; Out for delivery → `pill pill--out`; Ready for pickup → `pill pill--ready`; Delivered and Collected → `pill pill--done`; Cancelled → `pill pill--off`.
- [ ] **Detail:** `.link.small` "All orders" (no arrow); `.dhead` with `h1` (ref + pill; use h1, sized like the mock's `.dhead h2`) and the two actions (`.btn--line.btn--sm` "Cancel order", `.btn--maroon.btn--sm` next step); `.detail` grid of three `.panel`s with `h2` styled as the mock's `.detail h4` (Items, Delivery or Pickup, People). Items rows as the mock. Delivery actions `.btn--line.btn--sm` (drop the ↗). Card message: `<CardNote className="note--flat" mark={false} message={o.cardMessage} foot="Card message"/>` where `.note--flat { width: 100%; aspect-ratio: auto; transform: none; gap: 0.8rem; }` and its message is 1.5rem. The surprise notice: `.surprise { background: var(--lavender); color: #4a2459; border-radius: 10px; padding: 0.5rem 0.75rem; font-size: 0.9rem; font-weight: 600; }`. WhatsApp links use `.link`.
- [ ] Delete the old rules: `.admin__head*`, `.stats`, `.stat*`, `.tabs`, `.tab*`, `.table-wrap`, `.orders*`, `.order-card*`, `.order-cards*`, `.detail*`, `.detail-actions`, `.surprise`, `.status*`, `.card-msg*`, `.sum-row*`, `.summary-lines*`.
- [ ] Verify at 390 and 1360 with all three sample orders and each status (use the buttons, then "Reset demo"). `npm run build`. Commit: `Admin orders in the new look`

## Task 4.3: Products and the product editor

**Files:** `web/src/pages/admin/AdminProducts.tsx`, `admin.css`.

- [ ] **List:** h1 "Products" + `.btn--maroon` "New product" (drop the "+" if it reads oddly; keep the label otherwise). Intro line unchanged. Grid `.admin-products { display: grid; grid-template-columns: repeat(auto-fill, minmax(340px, 1fr)); gap: 1.1rem; }` (1 column under 640px). Each product: `article.panel.admin-product { display: grid; grid-template-columns: 76px 1fr; gap: 1rem; align-items: start; }` with a 76px round thumb (`<Frame product={p} shape="thumb" alt=""/>`), name as `h3` at 1.35rem, pill Live (`pill--done`) or Hidden (`pill--off`) on the same line right-aligned, category and "no photo yet" as `.small.muted`, prices line, then actions: `.btn--line.btn--sm` "Edit" and `.link.small` Hide/Show.
- [ ] **Editor modal:** `.modal__box--wide` (760px) with the Stage 3 modal look; title in Raffin; `.editor { display: grid; grid-template-columns: 220px 1fr; gap: 24px; }` (1 column under 640px). Photo side: a preview using `<Frame product={p} className="editor__art">` at full column width in the product's real frame shape, so she sees how it will hang; the upload button `.btn--line.btn--block` (keep the hidden file input technique); "Remove photo" `.link.small`; warning text in `--danger`. Fields `.field`; size rows `.option-row` (label input, `.money` input with its ₦ prefix, 44px × button); "+ Add a size" `.link.small`; the Live checkbox `.check`. Footer buttons `.btn--line` "Cancel", `.btn--maroon` "Save".
- [ ] Delete the old rules: `.admin-products`, `.admin-product*`, `.editor*`, and re-home in `admin.css` with token colours the shape rules still needed: `.file-btn*`, `.option-row`, `.money*`, `.icon-btn*` (44px square).
- [ ] `npm run build`. Commit: `Admin products in the new look`

## Task 4.4: Settings

**Files:** `web/src/pages/admin/AdminDelivery.tsx`, `admin.css`.

- [ ] h1 "Settings"; "Save changes" `.btn--maroon`; "Saved" notice in `--teal` 600 with `<Tick/>`. Error `.panel` with `--danger` text.
- [ ] Layout `.delivery-grid` unchanged in structure (two columns ≥ 861px). Each section is a `.panel` with `h2` at the `.detail h4` size. Help text `.small.muted`. Fields `.field`. Map: same `.map` look as checkout. Band rows keep their three-column grid; inputs get the `.field input` look; column headings are sentence case `.small.muted` (not uppercase). Units (`km`, `days`, ₦) stay inside the inputs as today. `.band-summary { background: var(--mint); color: var(--teal-deep); border-radius: 12px; padding: 0.7rem 0.9rem; }`. "Clear" buttons `.btn--line.btn--sm`.
- [ ] Delete the old rules: `.delivery-grid*`, `.saved`, `.bands*`, `.band-row*`, `.band-summary`, `.add-date*`, `.unit*` (re-home `.unit`, `.unit span`, `.unit input`, `.unit--days` in `admin.css`). After this task `styles.css` should hold almost nothing.
- [ ] `npm run shots`; overflow 0, no console errors. `npm run build`. Commit: `Admin settings in the new look`

**Stop. Gate 4 (`review-gates.md`).**
