import { useEffect } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import { feeRange, naira } from "../format";
import { useCartDetails, useStore } from "../store";
import { ProductArt } from "./Art";

export function QtyStepper({ value, onChange, label }: { value: number; onChange: (n: number) => void; label: string }) {
  return (
    <div className="qty" role="group" aria-label={label}>
      <button type="button" onClick={() => onChange(value - 1)} aria-label="Decrease">&minus;</button>
      <span aria-live="polite">{value}</span>
      <button type="button" onClick={() => onChange(value + 1)} aria-label="Increase">+</button>
    </div>
  );
}

export function CartDrawer() {
  const { cartOpen, setCartOpen, setQty, delivery } = useStore();
  const { lines, subtotal } = useCartDetails();
  const navigate = useNavigate();
  const { pathname } = useLocation();

  // Any page change (back button included) closes the drawer.
  useEffect(() => {
    setCartOpen(false);
  }, [pathname, setCartOpen]);

  useEffect(() => {
    if (!cartOpen) return;
    const onKey = (e: KeyboardEvent) => e.key === "Escape" && setCartOpen(false);
    window.addEventListener("keydown", onKey);
    return () => window.removeEventListener("keydown", onKey);
  }, [cartOpen, setCartOpen]);

  return (
    <>
      <div className={"scrim" + (cartOpen ? " is-open" : "")} onClick={() => setCartOpen(false)} />
      <aside className={"drawer" + (cartOpen ? " is-open" : "")} aria-hidden={!cartOpen} aria-label="Cart">
        <div className="drawer__head">
          <h2>Your cart</h2>
          <button className="icon-btn" onClick={() => setCartOpen(false)} aria-label="Close cart">&times;</button>
        </div>
        {lines.length === 0 ? (
          <div className="drawer__empty">
            <p>Your cart is empty.</p>
            <button className="btn btn--ghost" onClick={() => setCartOpen(false)}>Keep browsing</button>
          </div>
        ) : (
          <>
            <ul className="drawer__lines">
              {lines.map((l) => (
                <li key={l.productId + l.optionId} className="line">
                  <ProductArt product={l.product} className="line__art" />
                  <div className="line__body">
                    <p className="line__name">{l.product.name}</p>
                    {l.product.options.length > 1 && <p className="muted small">{l.option.label}</p>}
                    <div className="line__row">
                      <QtyStepper value={l.qty} label={`Quantity of ${l.product.name}`} onChange={(n) => setQty(l.productId, l.optionId, n)} />
                      <strong>{naira(l.lineTotal)}</strong>
                    </div>
                  </div>
                </li>
              ))}
            </ul>
            <div className="drawer__foot">
              <div className="sum-row"><span>Subtotal</span><strong>{naira(subtotal)}</strong></div>
              <p className="muted small">Delivery in Ife: {feeRange(delivery.bands.map((b) => b.fee))} by distance, added at checkout. Pickup is free.</p>
              <button
                className="btn btn--primary btn--block"
                onClick={() => { setCartOpen(false); navigate("/checkout"); }}
              >
                Checkout
              </button>
            </div>
          </>
        )}
      </aside>
    </>
  );
}
