import { useState, type FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import { DELIVERY_DATES, DELIVERY_ZONES } from "../data";
import { longDate, naira } from "../format";
import { useCartDetails, useStore } from "../store";

const CARD_LIMIT = 200;

export function Checkout() {
  const { placeOrder } = useStore();
  const { lines, subtotal } = useCartDetails();
  const navigate = useNavigate();

  const [f, setF] = useState({
    name: "", phone: "", email: "",
    isGift: false, recipientName: "", recipientPhone: "", cardMessage: "",
    fulfilment: "delivery" as "delivery" | "pickup",
    zone: DELIVERY_ZONES[0].id, address: "", date: DELIVERY_DATES[0], notes: "",
  });
  const [paying, setPaying] = useState(false);
  const [processing, setProcessing] = useState(false);
  const set = (k: keyof typeof f) => (e: { target: { value: string } }) => setF({ ...f, [k]: e.target.value });

  const zone = DELIVERY_ZONES.find((z) => z.id === f.zone)!;
  const deliveryFee = f.fulfilment === "delivery" ? zone.fee : 0;
  const total = subtotal + deliveryFee;

  if (lines.length === 0) {
    return (
      <main className="wrap page">
        <h1>Checkout</h1>
        <p className="muted">Your cart is empty.</p>
        <Link className="btn btn--primary" to="/">Back to the shop</Link>
      </main>
    );
  }

  const submit = (e: FormEvent) => {
    e.preventDefault();
    setPaying(true);
  };

  const pay = () => {
    setProcessing(true);
    setTimeout(() => {
      const order = placeOrder({
        items: lines.map((l) => ({ productId: l.productId, name: l.product.name, optionLabel: l.option.label, price: l.option.price, qty: l.qty })),
        subtotal, deliveryFee, total,
        customer: { name: f.name.trim(), phone: f.phone.trim(), email: f.email.trim() },
        isGift: f.isGift,
        recipient: f.isGift ? { name: f.recipientName.trim(), phone: f.recipientPhone.trim() } : undefined,
        cardMessage: f.cardMessage.trim() || undefined,
        fulfilment: f.fulfilment,
        zone: f.fulfilment === "delivery" ? zone.label : undefined,
        address: f.fulfilment === "delivery" ? f.address.trim() : undefined,
        date: f.date,
        notes: f.notes.trim() || undefined,
      });
      navigate(`/order/${order.ref}`);
    }, 1200);
  };

  return (
    <main className="wrap page">
      <Link to="/" className="back">&larr; Continue shopping</Link>
      <h1>Checkout</h1>

      <form className="checkout" onSubmit={submit}>
        <div className="checkout__form">
          <fieldset className="panel">
            <legend>Your details</legend>
            <label className="field"><span>Full name</span><input required value={f.name} onChange={set("name")} autoComplete="name" /></label>
            <div className="field-row">
              <label className="field"><span>Phone</span><input required type="tel" value={f.phone} onChange={set("phone")} autoComplete="tel" placeholder="0803 000 0000" /></label>
              <label className="field"><span>Email</span><input required type="email" value={f.email} onChange={set("email")} autoComplete="email" /></label>
            </div>
            <p className="muted small">We'll send your receipt and order updates here.</p>
          </fieldset>

          <fieldset className="panel">
            <legend>Is this a gift?</legend>
            <div className="toggle">
              <button type="button" className={!f.isGift ? "is-on" : ""} onClick={() => setF({ ...f, isGift: false })}>No, it's for me</button>
              <button type="button" className={f.isGift ? "is-on" : ""} onClick={() => setF({ ...f, isGift: true })}>Yes, send it to someone</button>
            </div>
            {f.isGift && (
              <div className="field-row">
                <label className="field"><span>Recipient's name</span><input required value={f.recipientName} onChange={set("recipientName")} /></label>
                <label className="field"><span>Recipient's phone</span><input required type="tel" value={f.recipientPhone} onChange={set("recipientPhone")} /></label>
              </div>
            )}
            <label className="field">
              <span>Message for the card <em className="muted">(optional)</em></span>
              <textarea rows={3} maxLength={CARD_LIMIT} value={f.cardMessage} onChange={set("cardMessage")} placeholder="Merry Christmas! With love from…" />
              <span className="field__hint">{f.cardMessage.length}/{CARD_LIMIT}</span>
            </label>
          </fieldset>

          <fieldset className="panel">
            <legend>Delivery</legend>
            <div className="toggle">
              <button type="button" className={f.fulfilment === "delivery" ? "is-on" : ""} onClick={() => setF({ ...f, fulfilment: "delivery" })}>Deliver it</button>
              <button type="button" className={f.fulfilment === "pickup" ? "is-on" : ""} onClick={() => setF({ ...f, fulfilment: "pickup" })}>I'll pick it up</button>
            </div>
            {f.fulfilment === "delivery" ? (
              <>
                <label className="field">
                  <span>Area</span>
                  <select value={f.zone} onChange={set("zone")}>
                    {DELIVERY_ZONES.map((z) => <option key={z.id} value={z.id}>{z.label} ({naira(z.fee)})</option>)}
                  </select>
                </label>
                <label className="field"><span>{f.isGift ? "Recipient's address" : "Delivery address"}</span><textarea required rows={2} value={f.address} onChange={set("address")} /></label>
              </>
            ) : (
              <p className="muted small">Pickup address and times are shared after you order.</p>
            )}
            <div className="field">
              <span>{f.fulfilment === "delivery" ? "Delivery date" : "Pickup date"}</span>
              <div className="date-chips">
                {DELIVERY_DATES.map((d) => (
                  <button type="button" key={d} className={"chip" + (f.date === d ? " is-on" : "")} onClick={() => setF({ ...f, date: d })}>{longDate(d)}</button>
                ))}
              </div>
            </div>
            <label className="field"><span>Anything else? <em className="muted">(optional)</em></span><input value={f.notes} onChange={set("notes")} placeholder="Gate code, landmark, best time to call…" /></label>
          </fieldset>
        </div>

        <aside className="checkout__summary panel">
          <h2>Order summary</h2>
          <ul className="summary-lines">
            {lines.map((l) => (
              <li key={l.productId + l.optionId}>
                <span>{l.qty} &times; {l.product.name}{l.product.options.length > 1 ? `, ${l.option.label}` : ""}</span>
                <span>{naira(l.lineTotal)}</span>
              </li>
            ))}
          </ul>
          <div className="sum-row"><span>Subtotal</span><span>{naira(subtotal)}</span></div>
          <div className="sum-row"><span>{f.fulfilment === "delivery" ? `Delivery (${zone.label})` : "Pickup"}</span><span>{deliveryFee ? naira(deliveryFee) : "Free"}</span></div>
          <div className="sum-row sum-row--total"><span>Total</span><span>{naira(total)}</span></div>
          <button className="btn btn--primary btn--block" type="submit">Pay {naira(total)}</button>
          <p className="muted small center">Card, bank transfer, USSD or OPay</p>
        </aside>
      </form>

      {paying && (
        <div className="modal" role="dialog" aria-modal="true" aria-label="Payment">
          <div className="modal__box">
            <p className="eyebrow">Demo payment</p>
            <h2>{naira(total)}</h2>
            <p className="muted">On the live site this step opens Paystack's secure checkout, where your customer pays by card, transfer, USSD or OPay. Nothing is charged in this demo.</p>
            <div className="modal__actions">
              <button className="btn btn--ghost" disabled={processing} onClick={() => setPaying(false)}>Cancel</button>
              <button className="btn btn--primary" disabled={processing} onClick={pay}>{processing ? "Confirming…" : "Simulate successful payment"}</button>
            </div>
          </div>
        </div>
      )}
    </main>
  );
}
