import { Link, useParams } from "react-router-dom";
import { longDate, naira } from "../format";
import { useStore } from "../store";

export function Confirmation() {
  const { ref } = useParams();
  const order = useStore().orders.find((o) => o.ref === ref);

  if (!order) {
    return (
      <main className="wrap page">
        <h1>Order not found</h1>
        <Link className="btn btn--primary" to="/">Back to the shop</Link>
      </main>
    );
  }

  return (
    <main className="wrap page confirm">
      <div className="confirm__badge" aria-hidden="true">&#10003;</div>
      <h1>Thank you, {order.customer.name.split(" ")[0]}!</h1>
      <p className="lead">Your order <strong>{order.ref}</strong> is paid and confirmed. A receipt is on its way to {order.customer.email}.</p>

      <div className="panel confirm__panel">
        <ul className="summary-lines">
          {order.items.map((i, n) => (
            <li key={n}><span>{i.qty} &times; {i.name}{i.optionLabel !== "Hamper" ? `, ${i.optionLabel}` : ""}</span><span>{naira(i.price * i.qty)}</span></li>
          ))}
        </ul>
        <div className="sum-row sum-row--total"><span>Paid</span><span>{naira(order.total)}</span></div>
        <dl className="facts">
          <dt>{order.fulfilment === "delivery" ? "Delivery" : "Pickup"}</dt>
          <dd>{longDate(order.date)}{order.address ? `, ${order.address}` : ""}</dd>
          {order.isGift && order.recipient && (<><dt>For</dt><dd>{order.recipient.name}</dd></>)}
          {order.cardMessage && (<><dt>Card</dt><dd>&ldquo;{order.cardMessage}&rdquo;</dd></>)}
        </dl>
      </div>

      <h2 className="confirm__next">What happens next</h2>
      <ol className="next-steps">
        <li>We bake and pack your order fresh.</li>
        <li>We call {order.isGift && order.recipient ? order.recipient.name : "you"} on the day to confirm {order.fulfilment === "delivery" ? "delivery" : "pickup"}.</li>
        <li>Questions? Reply to your receipt email with your order number.</li>
      </ol>
      <Link className="btn btn--ghost" to="/">Back to the shop</Link>
    </main>
  );
}
