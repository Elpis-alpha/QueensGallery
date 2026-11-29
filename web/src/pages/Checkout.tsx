import { useState, type FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import { MAP_HAS_SEARCH, MapPicker } from "../components/MapPicker";
import type { LatLng } from "../data";
import { addDays, longDate, naira, ordersClosed, todayLagos } from "../format";
import { distanceKm, feeFor } from "../geo";
import { useCartDetails, useStore } from "../store";

const CARD_LIMIT = 200;

export function Checkout() {
  const { placeOrder, delivery } = useStore();
  const { lines, subtotal } = useCartDetails();
  const navigate = useNavigate();

  const [f, setF] = useState({
    name: "", phone: "", email: "",
    isGift: false, recipientName: "", recipientPhone: "", cardMessage: "",
    fulfilment: "delivery" as "delivery" | "pickup",
    address: "", date: "", notes: "",
  });
  const [pin, setPin] = useState<LatLng>();
  const [locating, setLocating] = useState(false);
  const [error, setError] = useState("");
  const [paying, setPaying] = useState(false);
  const [processing, setProcessing] = useState(false);
  const set = (k: keyof typeof f) => (e: { target: { value: string } }) => setF({ ...f, [k]: e.target.value });

  const maxKm = Math.max(0, ...delivery.bands.map((b) => b.upToKm));
  const km = pin ? distanceKm(delivery.shop, pin) : undefined;
  const fee = km === undefined ? undefined : feeFor(km, delivery.bands);
  const outOfRange = km !== undefined && fee === null;
  const isDelivery = f.fulfilment === "delivery";
  const deliveryFee = isDelivery ? fee ?? 0 : 0;
  const total = subtotal + deliveryFee;
  const earliest = addDays(todayLagos(), delivery.noticeDays);
  const closed = ordersClosed(delivery.deadline);

  if (lines.length === 0) {
    return (
      <main className="wrap page">
        <h1>Checkout</h1>
        <p className="muted">Your cart is empty.</p>
        <Link className="btn btn--primary" to="/">Back to the shop</Link>
      </main>
    );
  }

  const useMyLocation = () => {
    if (!navigator.geolocation) return setError("Your browser can't share its location. Tap the map instead.");
    setLocating(true);
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        setPin({ lat: pos.coords.latitude, lng: pos.coords.longitude });
        setLocating(false);
        setError("");
      },
      () => {
        setLocating(false);
        setError("We couldn't get your location. Tap the map to place the pin instead.");
      },
      { enableHighAccuracy: true, timeout: 10000 },
    );
  };

  const submit = (e: FormEvent) => {
    e.preventDefault();
    if (closed) return setError(`Sorry, we stopped taking orders on ${longDate(delivery.deadline!)}.`);
    if (isDelivery && !pin) return setError("Place the pin on the map where we should deliver.");
    if (isDelivery && outOfRange) return setError("That spot is outside our delivery area. Choose pickup, or call us to arrange it.");
    if (!f.date) return setError(`Choose a ${isDelivery ? "delivery" : "pickup"} date.`);
    if (f.date < earliest) return setError(`The earliest ${isDelivery ? "delivery" : "pickup"} date is ${longDate(earliest)}.`);
    setError("");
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
        location: isDelivery ? pin : undefined,
        distanceKm: isDelivery ? km : undefined,
        address: isDelivery ? f.address.trim() : undefined,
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
              <button type="button" className={isDelivery ? "is-on" : ""} onClick={() => setF({ ...f, fulfilment: "delivery" })}>Deliver it</button>
              <button type="button" className={!isDelivery ? "is-on" : ""} onClick={() => setF({ ...f, fulfilment: "pickup" })}>I'll pick it up</button>
            </div>

            {isDelivery ? (
              <>
                <div className="field">
                  <span>{f.isGift ? "Where should we deliver it?" : "Where should we deliver?"}</span>
                  <p className="muted small map-help">{MAP_HAS_SEARCH ? "Search for a place near you or tap the map, then drag the pin to the exact spot." : "Tap the map on the exact spot, then drag the pin if you need to."} Delivery is within {maxKm} km of our shop in Ife.</p>
                  <MapPicker
                    center={pin ?? delivery.shop}
                    fixed={delivery.shop}
                    radiusKm={maxKm}
                    pin={pin}
                    pinLabel={f.isGift ? "Here" : "You"}
                    onPin={(p) => { setPin(p); setError(""); }}
                  />
                  <div className="map-bar">
                    <button type="button" className="btn btn--ghost btn--sm" onClick={useMyLocation} disabled={locating}>
                      {locating ? "Finding you…" : "Use my current location"}
                    </button>
                    {km !== undefined && (
                      outOfRange
                        ? <span className="map-status map-status--bad">{km} km away: outside our delivery area</span>
                        : <span className="map-status">{km} km from our shop &middot; <strong>{naira(fee!)}</strong></span>
                    )}
                  </div>
                </div>
                <label className="field">
                  <span>House number, street and area</span>
                  <textarea required rows={2} value={f.address} onChange={set("address")} placeholder="e.g. 12 Adeyemi Street, Mayfair" />
                </label>
              </>
            ) : (
              <div className="pickup-note">
                <span className="eyebrow">Pickup from</span>
                <p>{delivery.pickupAddress}</p>
              </div>
            )}

            <label className="field date-field">
              <span>{isDelivery ? "Delivery date" : "Pickup date"}</span>
              <input type="date" required min={earliest} value={f.date} onChange={set("date")} />
              <small className="muted">
                {f.date && f.date >= earliest
                  ? longDate(f.date)
                  : `Any day from ${longDate(earliest)}` + (delivery.noticeDays > 0 ? `. We need ${delivery.noticeDays === 1 ? "a day" : `${delivery.noticeDays} days`} to bake and pack your order.` : ".")}
              </small>
            </label>
            <label className="field"><span>Landmark or directions <em className="muted">(optional)</em></span><input value={f.notes} onChange={set("notes")} placeholder="Blue gate after the mosque, call on arrival…" /></label>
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
          <div className="sum-row">
            <span>{isDelivery ? (km !== undefined && !outOfRange ? `Delivery (${km} km)` : "Delivery") : "Pickup"}</span>
            <span>{!isDelivery ? "Free" : km === undefined ? <em className="muted">Place your pin</em> : outOfRange ? "—" : naira(deliveryFee)}</span>
          </div>
          <div className="sum-row sum-row--total"><span>Total</span><span>{naira(total)}</span></div>
          {error && <p className="error small" role="alert">{error}</p>}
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
