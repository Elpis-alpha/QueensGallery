import { Link } from "react-router-dom";
import { useCartDetails, useStore } from "../store";

export function DemoBanner() {
  return (
    <div className="demo-banner">
      Demo preview: no real payments are taken. <Link to="/admin">See the shop owner's side &rarr;</Link>
    </div>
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
          <svg viewBox="0 0 24 24" width="20" height="20" aria-hidden="true">
            <path d="M6 7h12l-1.2 11.2a2 2 0 0 1-2 1.8H9.2a2 2 0 0 1-2-1.8L6 7Z" fill="none" stroke="currentColor" strokeWidth="1.8" />
            <path d="M9 9V6a3 3 0 0 1 6 0v3" fill="none" stroke="currentColor" strokeWidth="1.8" />
          </svg>
          <span>Cart</span>
          {count > 0 && <span className="cart-btn__count">{count}</span>}
        </button>
      </div>
    </header>
  );
}

export function SiteFooter() {
  return (
    <footer className="site-footer">
      <div className="wrap">
        <p className="brand__name">Queensgallery</p>
        <p>Homemade cakes and Christmas hampers, baked to order.</p>
        <p className="muted">Questions about an order? Call or WhatsApp us. (Contact details to come.)</p>
      </div>
    </footer>
  );
}
