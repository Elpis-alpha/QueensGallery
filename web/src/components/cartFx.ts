// "Added to cart" motion: a dot arcs from the button to the floating cart, then both cart buttons bounce.

const reducedMotion = () => window.matchMedia?.("(prefers-reduced-motion: reduce)").matches;

function bumpCarts() {
  document.querySelectorAll<HTMLElement>(".cart-fab, .cart-btn").forEach((el) => {
    el.classList.remove("is-bumped");
    void el.offsetWidth; // restart the animation on repeated adds
    el.classList.add("is-bumped");
  });
}

export function flyToCart(from: HTMLElement) {
  // The floating cart is always in view; its box is centred on its spot even while it is still scaling in.
  const target = document.querySelector<HTMLElement>(".cart-fab");
  if (!target || reducedMotion() || !from.animate) return bumpCarts();

  const a = from.getBoundingClientRect();
  const b = target.getBoundingClientRect();
  const dx = b.left + b.width / 2 - (a.left + a.width / 2);
  const dy = b.top + b.height / 2 - (a.top + a.height / 2);

  // Two layers: x moves steadily, y rises then falls, so the dot travels in an arc.
  const x = document.createElement("div");
  x.className = "fly-x";
  x.style.left = `${a.left + a.width / 2}px`;
  x.style.top = `${a.top + a.height / 2}px`;
  const y = document.createElement("div");
  y.className = "fly-dot";
  x.appendChild(y);
  document.body.appendChild(x);

  const duration = 700;
  x.animate([{ transform: "translateX(0)" }, { transform: `translateX(${dx}px)` }], { duration, easing: "linear", fill: "forwards" });
  const fall = y.animate(
    [{ transform: "translateY(0) scale(1)" }, { transform: `translateY(${dy}px) scale(0.5)` }],
    { duration, easing: "cubic-bezier(0.5, -0.6, 0.8, 1)", fill: "forwards" },
  );
  fall.onfinish = () => {
    x.remove();
    bumpCarts();
  };
}
