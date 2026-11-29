import { Link, useParams } from "react-router-dom";
import { WhatsAppUs } from "../components/Contact";
import { longDate, naira } from "../format";
import { mapsLink } from "../geo";
import { displayPhone } from "../phone";
import { useStore } from "../store";

export function Confirmation() {
  const { ref } = useParams();
  const { orders, delivery } = useStore();
  const order = orders.find((o) => o.ref === ref);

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
      <p className="lead">
        Your order <strong>{order.ref}</strong> is paid and confirmed. A receipt is on its way to {order.customer.email}, and we'll call or WhatsApp you on {displayPhone(order.customer.phone)}.
      </p>

      <div className="panel confirm__panel">
        <ul className="summary-lines">
          {order.items.map((i, n) => (
            <li key={n}><span>{i.qty} &times; {i.name}{i.optionLabel !== "Hamper" ? `, ${i.optionLabel}` : ""}</span><span>{naira(i.price * i.qty)}</span></li>
          ))}
        </ul>
        <div className="sum-row sum-row--total"><span>Paid</span><span>{naira(order.total)}</span></div>
        <dl className="facts">
          <dt>{order.fulfilment === "delivery" ? "Delivery" : "Pickup"}</dt>
          <dd>
            {longDate(order.date)}{order.address ? `, ${order.address}` : ""}
            {order.fulfilment === "pickup" && (
              <>
                <br />{delivery.pickupAddress}
                <br /><a href={mapsLink(delivery.shop)} target="_blank" rel="noreferrer">Directions in Google Maps &#8599;</a>
              </>
            )}
          </dd>
          {order.isGift && order.recipient && (<><dt>For</dt><dd>{order.recipient.name}</dd></>)}
          {order.cardMessage && (<><dt>Card</dt><dd>&ldquo;{order.cardMessage}&rdquo;</dd></>)}
        </dl>
      </div>

      <h2 className="confirm__next">What happens next</h2>
      <ol className="next-steps">
        <li>We bake and pack your order fresh.</li>
        <li>
          {order.fulfilment === "pickup"
            ? "We call you when it's ready to collect."
            : `We call ${order.isGift && order.recipient && !order.surprise ? order.recipient.name : "you"} on the day to arrange delivery.`}
        </li>
        <li>Questions? <WhatsAppUs text={`Hello, it's about my order ${order.ref}.`}>WhatsApp us</WhatsAppUs> with your order number, {order.ref}.</li>
      </ol>
      <Link className="btn btn--ghost" to="/">Back to the shop</Link>
    </main>
  );
}
