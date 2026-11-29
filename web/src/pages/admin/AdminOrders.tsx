import { useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import type { Order, OrderStatus } from "../../data";
import { dateTime, longDate, naira, paystackFee } from "../../format";
import { mapsLink } from "../../geo";
import { displayPhone, waLink, waShare } from "../../phone";
import { useStore } from "../../store";

const FILTERS: (OrderStatus | "All")[] = ["All", "Paid", "Out for delivery", "Ready for pickup", "Delivered", "Collected", "Cancelled"];
const OPEN: OrderStatus[] = ["Paid", "Out for delivery", "Ready for pickup"];
const statusClass = (s: OrderStatus) => "status status--" + s.toLowerCase().replace(/ /g, "-");
const where = (o: { fulfilment: string; distanceKm?: number }) =>
  o.fulfilment === "delivery" ? `Delivery, ${o.distanceKm ?? "?"} km` : "Pickup";
const itemSummary =(items: { name: string; optionLabel: string; qty: number }[]) =>
  items.map((i) => `${i.qty} × ${i.name}${i.optionLabel !== "Hamper" ? ` (${i.optionLabel})` : ""}`).join(", ");

export function AdminOrders() {
  const { orders } = useStore();
  const navigate = useNavigate();
  const [filter, setFilter] = useState<(typeof FILTERS)[number]>("All");

  const live = orders.filter((o) => o.status !== "Cancelled");
  const takings = live.reduce((s, o) => s + o.total, 0);
  const fees = live.reduce((s, o) => s + paystackFee(o.total), 0);
  const shown = filter === "All" ? orders : orders.filter((o) => o.status === filter);

  return (
    <>
      <div className="admin__head">
        <h1>Orders</h1>
      </div>

      <div className="stats">
        <div className="stat"><span className="stat__label">Orders</span><span className="stat__value">{live.length}</span></div>
        <div className="stat"><span className="stat__label">Still to do</span><span className="stat__value">{orders.filter((o) => OPEN.includes(o.status)).length}</span></div>
        <div className="stat"><span className="stat__label">Takings</span><span className="stat__value">{naira(takings)}</span></div>
        <div className="stat"><span className="stat__label">After Paystack fees (est.)</span><span className="stat__value">{naira(takings - fees)}</span></div>
      </div>

      <div className="tabs" role="tablist">
        {FILTERS.map((s) => (
          <button key={s} role="tab" aria-selected={filter === s} className={"tab" + (filter === s ? " is-on" : "")} onClick={() => setFilter(s)}>
            {s}<span className="tab__count">{s === "All" ? orders.length : orders.filter((o) => o.status === s).length}</span>
          </button>
        ))}
      </div>

      {shown.length === 0 ? (
        <p className="muted panel">No orders here.</p>
      ) : (
        <div className="table-wrap">
          <table className="orders">
            <thead>
              <tr><th>Order</th><th>Customer</th><th>Items</th><th>For</th><th className="num">Total</th><th>Status</th></tr>
            </thead>
            <tbody>
              {shown.map((o) => (
                <tr key={o.ref} onClick={() => navigate(`/admin/orders/${o.ref}`)} tabIndex={0} onKeyDown={(e) => e.key === "Enter" && navigate(`/admin/orders/${o.ref}`)}>
                  <td><strong>{o.ref}</strong><span className="muted small block">{dateTime(o.createdAt)}</span></td>
                  <td>{o.customer.name}<span className="muted small block">{displayPhone(o.customer.phone)}</span></td>
                  <td className="orders__items">{itemSummary(o.items)}</td>
                  <td>{longDate(o.date)}<span className="muted small block">{where(o)}</span></td>
                  <td className="num">{naira(o.total)}</td>
                  <td><span className={statusClass(o.status)}>{o.status}</span></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {/* Phones get cards instead of the table. */}
      <ul className="order-cards">
        {shown.map((o) => (
          <li key={o.ref}>
            <Link to={`/admin/orders/${o.ref}`} className="order-card panel">
              <div className="order-card__top">
                <strong>{o.ref}</strong>
                <span className={statusClass(o.status)}>{o.status}</span>
              </div>
              <p className="order-card__items">{itemSummary(o.items)}</p>
              <div className="order-card__meta">
                <span>{o.customer.name}<span className="muted small block">{longDate(o.date)} &middot; {where(o)}</span></span>
                <strong>{naira(o.total)}</strong>
              </div>
            </Link>
          </li>
        ))}
      </ul>
    </>
  );
}

// The next step depends on how the order leaves the shop.
const nextStep = (o: Order): { label: string; to: OrderStatus } | undefined => {
  if (o.fulfilment === "pickup") {
    if (o.status === "Paid") return { label: "Mark ready for pickup", to: "Ready for pickup" };
    if (o.status === "Ready for pickup") return { label: "Mark collected", to: "Collected" };
    return undefined;
  }
  if (o.status === "Paid") return { label: "Mark out for delivery", to: "Out for delivery" };
  if (o.status === "Out for delivery") return { label: "Mark delivered", to: "Delivered" };
  return undefined;
};

// Everything the rider needs, in one WhatsApp message the owner forwards.
const riderMessage = (o: Order) =>
  [
    `Delivery ${o.ref}, ${longDate(o.date)}`,
    `To: ${o.isGift && o.recipient ? `${o.recipient.name}, ${displayPhone(o.recipient.phone)}` : `${o.customer.name}, ${displayPhone(o.customer.phone)}`}`,
    o.surprise ? `Surprise: call ${o.customer.name} on ${displayPhone(o.customer.phone)} first, not the recipient` : "",
    `Address: ${o.address ?? ""}`,
    o.notes ? `Note: ${o.notes}` : "",
    o.location ? `Pin: ${mapsLink(o.location)}` : "",
    `Items: ${itemSummary(o.items)}`,
    o.cardMessage ? `Card: "${o.cardMessage}"` : "",
  ].filter(Boolean).join("\n");

export function AdminOrderDetail() {
  const { ref } = useParams();
  const { orders, setOrderStatus } = useStore();
  const o = orders.find((x) => x.ref === ref);

  if (!o) return <p>Order not found. <Link to="/admin/orders">Back to orders</Link></p>;
  const next = nextStep(o);
  const waCustomer = waLink(o.customer.phone, `Hello ${o.customer.name.split(" ")[0]}, it's Queensgallery about your order ${o.ref}.`);
  const waRecipient = o.recipient ? waLink(o.recipient.phone, `Hello ${o.recipient.name.split(" ")[0]}, it's Queensgallery. We have a delivery for you.`) : null;
  const fee = paystackFee(o.total);

  return (
    <>
      <Link to="/admin/orders" className="back">&larr; All orders</Link>
      <div className="admin__head">
        <h1>{o.ref} <span className={statusClass(o.status)}>{o.status}</span></h1>
        <div className="admin__head-actions">
          {o.status === "Paid" && (
            <button className="btn btn--ghost" onClick={() => confirm("Cancel this order? Refund the customer from Paystack.") && setOrderStatus(o.ref, "Cancelled")}>Cancel order</button>
          )}
          {next && <button className="btn btn--primary" onClick={() => setOrderStatus(o.ref, next.to)}>{next.label}</button>}
        </div>
      </div>

      <div className="detail">
        <section className="panel">
          <h2>Items</h2>
          <ul className="summary-lines">
            {o.items.map((i, n) => (
              <li key={n}><span>{i.qty} &times; {i.name}{i.optionLabel !== "Hamper" ? `, ${i.optionLabel}` : ""}</span><span>{naira(i.price * i.qty)}</span></li>
            ))}
          </ul>
          <div className="sum-row"><span>Subtotal</span><span>{naira(o.subtotal)}</span></div>
          <div className="sum-row"><span>Delivery</span><span>{o.deliveryFee ? naira(o.deliveryFee) : "Free"}</span></div>
          <div className="sum-row sum-row--total"><span>Paid</span><span>{naira(o.total)}</span></div>
          <div className="sum-row muted small"><span>Paystack fee (est.)</span><span>&minus;{naira(fee)}</span></div>
          <div className="sum-row"><span>You receive</span><strong>{naira(o.total - fee)}</strong></div>
        </section>

        <section className="panel">
          <h2>{o.fulfilment === "delivery" ? "Delivery" : "Pickup"}</h2>
          <dl className="facts">
            <dt>Date</dt><dd>{longDate(o.date)}</dd>
            {o.fulfilment === "delivery" && (<><dt>Address</dt><dd>{o.address}</dd><dt>Distance</dt><dd>{o.distanceKm} km from the shop</dd></>)}
            {o.notes && (<><dt>Note</dt><dd>{o.notes}</dd></>)}
          </dl>
          <div className="detail-actions">
            {o.location && (
              <a className="btn btn--ghost btn--sm" href={mapsLink(o.location)} target="_blank" rel="noreferrer">Open the pin in Google Maps &#8599;</a>
            )}
            {o.fulfilment === "delivery" && (
              <a className="btn btn--ghost btn--sm" href={waShare(riderMessage(o))} target="_blank" rel="noreferrer">Send to rider on WhatsApp</a>
            )}
          </div>
          {o.cardMessage && (
            <div className="card-msg">
              <span className="eyebrow">Card message</span>
              <p>&ldquo;{o.cardMessage}&rdquo;</p>
            </div>
          )}
        </section>

        <section className="panel">
          <h2>People</h2>
          <dl className="facts">
            <dt>Ordered by</dt>
            <dd>
              {o.customer.name}<br /><a href={`tel:${o.customer.phone}`}>{displayPhone(o.customer.phone)}</a><br /><span className="muted">{o.customer.email}</span>
              {waCustomer && <><br /><a className="wa-link" href={waCustomer} target="_blank" rel="noreferrer">WhatsApp customer</a></>}
            </dd>
            {o.isGift && o.recipient && (
              <>
                <dt>Gift for</dt>
                <dd>
                  {o.recipient.name}<br /><a href={`tel:${o.recipient.phone}`}>{displayPhone(o.recipient.phone)}</a>
                  {waRecipient && <><br /><a className="wa-link" href={waRecipient} target="_blank" rel="noreferrer">WhatsApp recipient</a></>}
                  {o.surprise && <p className="surprise">It's a surprise: arrange delivery with the buyer, not the recipient.</p>}
                </dd>
              </>
            )}
            <dt>Placed</dt><dd>{dateTime(o.createdAt)}</dd>
          </dl>
        </section>
      </div>
    </>
  );
}
