import { useEffect, useState } from "react";
import { Link, useLocation } from "react-router-dom";
import { useCartDetails, useStore } from "../store";
import { mapsLink } from "../geo";
import { ContactLines } from "./Contact";

export function DemoBanner() {
  return (
    <div className="demo-banner">
      Demo preview: no real payments are taken. <Link to="/admin">See the shop owner's side &rarr;</Link>
    </div>
  );
}

function CartIcon({ size = 20 }: { size?: number }) {
  return (
    <svg viewBox="0 0 24 24" width={size} height={size} aria-hidden="true">
      <path d="M6 7h12l-1.2 11.2a2 2 0 0 1-2 1.8H9.2a2 2 0 0 1-2-1.8L6 7Z" fill="none" stroke="currentColor" strokeWidth="1.8" />
      <path d="M9 9V6a3 3 0 0 1 6 0v3" fill="none" stroke="currentColor" strokeWidth="1.8" />
    </svg>
  );
}

export function SiteHeader() {
  const { setCartOpen } = useStore();
  const { count } = useCartDetails();
  return (
    <header className="site-header">
      <div className="wrap site-header__inner">
        <Link to="/" className="brand">
          <span className="brand__mark">Q</span>
          <span>
            <span className="brand__name">Queensgallery</span>
            <span className="brand__tag">Cakes &amp; hampers</span>
          </span>
        </Link>
        <button className="cart-btn" onClick={() => setCartOpen(true)} aria-label={`Open cart, ${count} items`}>
          <CartIcon />
          <span>Cart</span>
          {count > 0 && <span className="cart-btn__count">{count}</span>}
        </button>
      </div>
    </header>
  );
}

// Floating cart at the bottom right, so shoppers never have to scroll up. Shown once the cart has something in it.
export function CartFab() {
  const { cartOpen, setCartOpen } = useStore();
  const { count } = useCartDetails();
  const { pathname } = useLocation();
  const shown = count > 0 && !cartOpen && pathname !== "/checkout";
  return (
    <button
      className={"cart-fab" + (shown ? " is-shown" : "")}
      onClick={() => setCartOpen(true)}
      aria-label={`Open cart, ${count} items`}
      aria-hidden={!shown}
      tabIndex={shown ? 0 : -1}
    >
      <CartIcon size={26} />
      {count > 0 && <span className="cart-fab__count">{count}</span>}
    </button>
  );
}

export function AddedToast() {
  const { lastAdded, cartOpen, setCartOpen } = useStore();
  const { pathname } = useLocation();
  const [shown, setShown] = useState(false);

  useEffect(() => {
    if (!lastAdded) return;
    setShown(true);
    const t = setTimeout(() => setShown(false), 3200);
    return () => clearTimeout(t);
  }, [lastAdded?.n]);

  const visible = shown && !cartOpen && pathname !== "/checkout";
  return (
    <div className={"toast" + (visible ? " is-shown" : "")} role="status" aria-live="polite">
      {lastAdded && (
        <>
          <span className="toast__tick" aria-hidden="true">✓</span>
          <span className="toast__text">Added <strong>{lastAdded.text}</strong></span>
          <button className="toast__btn" tabIndex={visible ? 0 : -1} onClick={() => { setShown(false); setCartOpen(true); }}>
            View cart
          </button>
        </>
      )}
    </div>
  );
}

export function SiteFooter() {
  const { delivery } = useStore();
  return (
    <footer className="site-footer">
      <div className="wrap">
        <p className="brand__name">Queensgallery</p>
        <p>Homemade cakes and Christmas hampers, baked to order.</p>
        <ContactLines />
        <p className="muted small">
          Our shop: {delivery.pickupAddress}.{" "}
          <a href={mapsLink(delivery.shop)} target="_blank" rel="noreferrer">Open in Google Maps</a>
        </p>
      </div>
    </footer>
  );
}
