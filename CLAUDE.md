# CLAUDE.md

Online shop for **Queensgallery**, a friend's home bakery and cooking business. The first use is a **Christmas 2026 sale**: customers order and pay on the site. Later the owner wants the whole business on it.

## Layout

| Folder | What |
| --- | --- |
| `web/` | Frontend: Vite + React 18 + TypeScript, `react-router-dom` with `HashRouter` (GitHub Pages has no SPA rewrites). Today it is a **UI-only demo**: no backend, state in `localStorage` (`src/store.tsx`), data in `src/data.ts`. It is meant to grow into the real frontend: replace the store's functions with API calls, keep the screens. |
| `api/` | (not started) Kotlin / Spring Boot API. |
| `.github/workflows/deploy-web.yml` | Builds `web/` and publishes it to GitHub Pages on every push to `main` that touches `web/`. |

Run the demo: `cd web && npm install && npm run dev`. Build: `npm run build` (type-checks, then `dist/`).

## The demo

- **Shop** (`/`): the cake with a size picker, hampers with "What's inside", cart drawer.
- **Checkout** (`/checkout`): buyer details, gift toggle (recipient name and phone), card message (200 chars), delivery or pickup, area, delivery date. "Pay" opens a fake payment step; the real one is Paystack.
- **Confirmation** (`/order/:ref`).
- **Admin** (`/admin`, any password): orders (stats, status filter, table on desktop, cards on phones), order detail (status: Paid → Out for delivery → Delivered, or Cancelled; estimated Paystack fee and net), products (edit name, section, description, sizes and prices, contents, show/hide, photo upload resized in the browser; add a product).
- **Reset demo** in the admin bar restores the sample orders and products.
- No product photos exist yet, so `components/Art.tsx` draws SVG placeholders; an uploaded photo replaces one.
- Newer Chrome returns a promise from `window.scrollTo`, so effects must use a block body (`useEffect(() => { … })`), never an expression body that returns a value.

## Catalogue (from the owner, 23 Nov 2026)

| Item | Price |
| --- | --- |
| Rich fruity Christmas cake: loaf / 6″ / 8″ | ₦10,000 / ₦20,000 / ₦28,000 |
| Santa 4 Family hamper | ₦130,000 |
| Santa for Friends hamper | ₦65,000 |

The hamper contents are in `web/src/data.ts`, taken from her latest message (12:10, which dropped "Baskets" and "Net").

## Decisions so far

- **Payments: Paystack.** It has no setup or monthly fee, and charges 1.5% + ₦100 per payment (₦100 waived under ₦2,500), capped at ₦2,000. "Pay with OPay" is part of Paystack checkout at the same rate, so OPay needs no separate integration. A Starter Business account (no CAC) has a lifetime collection cap; check it before the Christmas rush. `format.ts` `paystackFee` implements the rate.
- **Admin portal:** the owner creates products, uploads photos and sets prices. Only products marked visible show in the shop. Orders matter most to her during the rush.
- **Database:** Prisma Postgres free plan (200k operations a month, 2 GB, no backups, so add a nightly `pg_dump`). Connect directly, not through Prisma Accelerate (retired 1 Dec 2026). Photos go to file storage (Cloudinary or S3), never in the database.
- **Hosting the API:** the brother's VPS is preferred if it has about 512 MB free (Docker Compose + Caddy for HTTPS; API memory capped). Fallbacks: Railway Hobby (about $5 a month) or AWS Lambda + SnapStart. Railway's free plan is too small for a JVM.
- **Frontend hosting:** GitHub Pages for the demo; Vercel, Netlify or Cloudflare Pages later.

## Open questions for the owner

1. Delivery zones and fees, and the pickup address. The demo's zones (Lagos Mainland ₦3,000, Island ₦4,000, Lekki/Ajah ₦5,000), dates (15–24 Dec) and order deadline (20 Dec) are **placeholders**.
2. Last order date, delivery dates, and how many orders a day she can bake.
3. Santa 4 Family: does it include the 8″ cake or a loaf? (Her list says "8″ rich fruity Christmas cake loaf".) Were Baskets and Net removed on purpose?
4. Is the business CAC-registered (affects the Paystack account type and cap)?
5. Does she absorb the Paystack fee or pass it on?
6. Contact phone and WhatsApp for the footer.
7. Photos for each product.

**Owed to her before the build:** a pricing doc (Word) with sample orders and what Paystack takes, plus hosting costs, for her approval. For this user, "a doc" always means a Word `.docx` they can send, never a Claude artifact.
