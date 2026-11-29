import { useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import type { OrderStatus } from "../../data";
import { dateTime, longDate, naira, paystackFee } from "../../format";
import { mapsLink } from "../../geo";
import { useStore } from "../../store";

const FILTERS: (OrderStatus | "All")[] = ["All", "Paid", "Out for delivery", "Delivered", "Cancelled"];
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
        <div className="stat"><span className="stat__label">To deliver</span><span className="stat__value">{orders.filter((o) => o.status === "Paid" || o.status === "Out for delivery").length}</span></div>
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
                  <td>{o.customer.name}<span className="muted small block">{o.customer.phone}</span></td>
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

const NEXT: Partial<Record<OrderStatus, { label: string; to: OrderStatus }>> = {
  Paid: { label: "Mark out for delivery", to: "Out for delivery" },
  "Out for delivery": { label: "Mark delivered", to: "Delivered" },
};

export function AdminOrderDetail() {
  const { ref } = useParams();
  const { orders, setOrderStatus } = useStore();
  const o = orders.find((x) => x.ref === ref);

  if (!o) return <p>Order not found. <Link to="/admin/orders">Back to orders</Link></p>;
  const next = NEXT[o.status];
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
            {o.notes && (<><dt>Landmark</dt><dd>{o.notes}</dd></>)}
          </dl>
          {o.location && (
            <a className="btn btn--ghost btn--sm maps-btn" href={mapsLink(o.location)} target="_blank" rel="noreferrer">
              Open the pin in Google Maps &#8599;
            </a>
          )}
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
            <dt>Ordered by</dt><dd>{o.customer.name}<br /><a href={`tel:${o.customer.phone}`}>{o.customer.phone}</a><br /><span className="muted">{o.customer.email}</span></dd>
            {o.isGift && o.recipient && (<><dt>Gift for</dt><dd>{o.recipient.name}<br /><a href={`tel:${o.recipient.phone}`}>{o.recipient.phone}</a></dd></>)}
            <dt>Placed</dt><dd>{dateTime(o.createdAt)}</dd>
          </dl>
        </section>
      </div>
    </>
  );
}
