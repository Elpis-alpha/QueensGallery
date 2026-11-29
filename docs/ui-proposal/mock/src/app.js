(() => {
  const $ = (s, r = document) => r.querySelector(s);
  const $$ = (s, r = document) => [...r.querySelectorAll(s)];
  const naira = (n) => "₦" + n.toLocaleString("en-NG");
  const calm = matchMedia("(prefers-reduced-motion: reduce)").matches;
  document.documentElement.classList.add("js");

  // ---------- screens ----------
  const VIEWS = ["shop", "checkout", "confirmed", "orders", "blocks"];
  const SECTIONS = ["cakes", "hampers", "find"];
  let current = "";
  function show(name, instant) {
    if (name === current) return;
    const swap = () => {
      current = name;
      $$(".view").forEach((v) => v.classList.toggle("is-on", v.id === "v-" + name));
      $$(".proto__tabs a").forEach((a) => a.classList.toggle("is-on", a.getAttribute("href") === "#" + name));
      window.scrollTo(0, 0);
      closeCart();
      if (name === "checkout") renderSummary();
      requestAnimationFrame(watch);
    };
    if (!instant && !calm && document.startViewTransition) document.startViewTransition(swap);
    else swap();
  }
  function route() {
    const h = location.hash.slice(1);
    if (SECTIONS.includes(h)) {
      show("shop", true);
      requestAnimationFrame(() => $("#" + h)?.scrollIntoView({ behavior: calm ? "auto" : "smooth" }));
    } else show(VIEWS.includes(h) ? h : "shop", !current);
  }
  addEventListener("hashchange", route);
  document.addEventListener("click", (e) => {
    const a = e.target.closest("a[data-scroll]");
    if (!a) return;
    e.preventDefault();
    $(a.getAttribute("href"))?.scrollIntoView({ behavior: calm ? "auto" : "smooth" });
  });

  // ---------- pictures settle on the wall; the card writes itself ----------
  let io;
  function watch() {
    io?.disconnect();
    io = new IntersectionObserver((es) => es.forEach((e) => { if (e.isIntersecting) { e.target.classList.add("is-seen"); io.unobserve(e.target); } }), { threshold: 0.35 });
    $$(".view.is-on .hang:not(.is-seen), .view.is-on .seen:not(.is-seen)").forEach((el) => io.observe(el));
  }

  // ---------- the cake turns as you scroll ----------
  const turn = $("#turn");
  let ticking = false;
  if (!calm) addEventListener("scroll", () => {
    if (ticking) return;
    ticking = true;
    requestAnimationFrame(() => { turn.style.transform = `rotate(${(scrollY * 0.07).toFixed(2)}deg)`; ticking = false; });
  }, { passive: true });

  // ---------- Christmas: a few strokes of the pattern light up ----------
  const hero = $("#hero");
  function lights() {
    $$(".lit", hero).forEach((n) => n.remove());
    const w = hero.offsetWidth, h = hero.offsetHeight, cols = Math.floor(w / 57), rows = Math.floor(h / 76.2);
    const n = Math.min(12, Math.max(6, Math.round(cols / 2.2))), used = new Set();
    for (let i = 0; i < n * 6 && used.size < n; i++) {
      const half = Math.random() < 0.5, c = Math.floor(Math.random() * cols), r = Math.floor(Math.random() * rows), key = `${half}-${c}-${r}`;
      // Lights stay off the words: the top row, and the side (or, on phones, the foot) where the cake hangs.
      const clear = (r === 0 && !half) || (w >= 860 ? c * 57 > w * 0.58 : r * 76.2 > h * 0.66);
      if (!clear || used.has(key)) continue;
      used.add(key);
      const el = document.createElement("i");
      el.className = "lit";
      el.style.left = c * 57 + (half ? 28.5 : 0) + "px";
      el.style.top = r * 76.2 + (half ? 38.1 : 0) + "px";
      el.style.animationDelay = (-Math.random() * 4.6).toFixed(2) + "s";
      el.style.animationDuration = (3.6 + Math.random() * 3).toFixed(2) + "s";
      hero.appendChild(el);
    }
  }
  let rt; addEventListener("resize", () => { clearTimeout(rt); rt = setTimeout(lights, 200); });

  // ---------- catalogue and cart ----------
  const SIZES = {
    loaf: { label: "Loaf", price: 10000, img: "img/loaf.webp", w: "70%", dim: "", alt: "Rich Fruity Christmas Cake, loaf" },
    "6in": { label: "6″ round", price: 20000, img: "img/cake-round-b.webp", w: "57%", dim: "6 inches across", alt: "Rich Fruity Christmas Cake, 6 inch round" },
    "8in": { label: "8″ round", price: 28000, img: "img/cake-round.webp", w: "76%", dim: "8 inches across", alt: "Rich Fruity Christmas Cake, 8 inch round" },
  };
  const HAMPERS = {
    family: { name: "Santa 4 Family", price: 150000, img: "img/hamper-family.webp" },
    friends: { name: "Santa 4 Friends", price: 75000, img: "img/hamper-friends.webp" },
  };
  let size = "8in";
  const cart = []; // { key, name, sub, price, img, qty }

  const piece = $("#piece"), pieceImg = $("#pieceImg"), priceEl = $("#cakePrice"), dim = $("#dim");
  $$(".size").forEach((b) => b.addEventListener("click", () => {
    if (b.dataset.size === size) return;
    size = b.dataset.size;
    const s = SIZES[size];
    $$(".size").forEach((x) => x.setAttribute("aria-checked", String(x === b)));
    piece.style.setProperty("--w", s.w);
    piece.classList.toggle("is-loaf", size === "loaf");
    if (s.dim) dim.textContent = s.dim;
    pieceImg.style.opacity = 0;
    setTimeout(() => { pieceImg.src = s.img; pieceImg.alt = s.alt; pieceImg.onload = () => (pieceImg.style.opacity = 1); }, calm ? 0 : 180);
    priceEl.classList.remove("is-in"); priceEl.classList.add("is-out");
    setTimeout(() => { priceEl.innerHTML = `<span class="naira">₦</span>${s.price.toLocaleString("en-NG")}`; priceEl.classList.remove("is-out"); priceEl.classList.add("is-in"); }, calm ? 0 : 240);
  }));

  $$("[data-inside]").forEach((b) => b.addEventListener("click", () => {
    const box = b.closest(".hamper__body").querySelector(".inside"), open = box.classList.toggle("is-open");
    b.setAttribute("aria-expanded", String(open));
    b.dataset.more = b.dataset.more || b.textContent;
    b.textContent = open ? "Hide the list" : b.dataset.more;
  }));

  function add(item) {
    const hit = cart.find((l) => l.key === item.key);
    if (hit) hit.qty++; else cart.push({ ...item, qty: 1 });
    renderCart();
  }
  const fab = $("#fab"), toast = $("#toast");
  let toastT;
  $$("[data-add]").forEach((b) => b.addEventListener("click", () => {
    const id = b.dataset.add;
    const item = id === "cake"
      ? { key: "cake-" + size, name: "Rich Fruity Christmas Cake", sub: SIZES[size].label, price: SIZES[size].price, img: SIZES[size].img }
      : { key: id, name: HAMPERS[id].name, sub: "", price: HAMPERS[id].price, img: HAMPERS[id].img };
    add(item);
    const was = b.textContent;
    b.classList.add("is-added"); b.textContent = "Added ✓";
    setTimeout(() => { b.classList.remove("is-added"); b.textContent = was === "Added ✓" ? "Add to cart" : was; }, 1500);
    fly(b, item.img);
    $("#toastText").innerHTML = `Added <b>${item.name}${item.sub ? ", " + item.sub : ""}</b>`;
    toast.classList.add("is-on");
    clearTimeout(toastT); toastT = setTimeout(() => toast.classList.remove("is-on"), 3200);
  }));

  function fly(from, src) {
    if (calm || !from.animate) return bump();
    const a = from.getBoundingClientRect(), t = fab.getBoundingClientRect();
    const img = document.createElement("img");
    img.className = "fly"; img.src = src; img.alt = "";
    document.body.appendChild(img);
    const x0 = a.left + a.width / 2 - 27, y0 = a.top + a.height / 2 - 27, x1 = t.left + t.width / 2 - 27, y1 = t.top + t.height / 2 - 27;
    const lift = Math.min(y0, y1) - 110;
    img.animate([
      { transform: `translate(${x0}px, ${y0}px) scale(.4)`, opacity: 0 },
      { transform: `translate(${x0 + (x1 - x0) * 0.25}px, ${lift + (y0 - lift) * 0.35}px) scale(1)`, opacity: 1, offset: 0.25 },
      { transform: `translate(${x0 + (x1 - x0) * 0.7}px, ${lift}px) scale(.85)`, opacity: 1, offset: 0.6 },
      { transform: `translate(${x1}px, ${y1}px) scale(.3)`, opacity: 0.6 },
    ], { duration: 780, easing: "cubic-bezier(.4,0,.2,1)" }).onfinish = () => { img.remove(); bump(); };
  }
  function bump() {
    [fab, ...$$(".cart-btn .count")].forEach((el) => { el.classList.remove("is-bump"); void el.offsetWidth; el.classList.add("is-bump"); });
  }

  const drawer = $("#drawer"), scrim = $("#scrim");
  function openCart() { drawer.classList.add("is-on"); scrim.classList.add("is-on"); drawer.setAttribute("aria-hidden", "false"); toast.classList.remove("is-on"); renderCart(); }
  function closeCart() { drawer.classList.remove("is-on"); scrim.classList.remove("is-on"); drawer.setAttribute("aria-hidden", "true"); renderCart(); }
  $$("[data-open-cart]").forEach((b) => b.addEventListener("click", openCart));
  [scrim, $("#closeCart"), $("#keepBrowsing"), $("#goCheckout")].forEach((el) => el.addEventListener("click", closeCart));
  addEventListener("keydown", (e) => e.key === "Escape" && closeCart());

  function renderCart() {
    const count = cart.reduce((s, l) => s + l.qty, 0), sub = cart.reduce((s, l) => s + l.qty * l.price, 0);
    $$("[data-count]").forEach((c) => { c.textContent = count; if (c.closest(".cart-btn")) c.hidden = !count; });
    fab.classList.toggle("is-on", count > 0 && !drawer.classList.contains("is-on") && current === "shop");
    $("#cartEmpty").hidden = count > 0; $("#cartLines").hidden = !count; $("#cartFoot").hidden = !count;
    $("#cartSub").textContent = naira(sub);
    $("#cartLines").innerHTML = cart.map((l, i) => `<li class="line" style="--i:${i}"><img src="${l.img}" alt=""><div><p class="line__name">${l.name}</p>${l.sub ? `<p class="small muted">${l.sub}</p>` : ""}<div class="line__row"><div class="qty"><button data-q="-1" data-k="${l.key}" aria-label="Decrease">−</button><span>${l.qty}</span><button data-q="1" data-k="${l.key}" aria-label="Increase">+</button></div><b class="num">${naira(l.qty * l.price)}</b></div></div></li>`).join("");
  }
  $("#cartLines").addEventListener("click", (e) => {
    const b = e.target.closest("[data-q]"); if (!b) return;
    const i = cart.findIndex((l) => l.key === b.dataset.k); cart[i].qty += +b.dataset.q; if (cart[i].qty < 1) cart.splice(i, 1);
    drawer.classList.remove("is-on"); void drawer.offsetWidth; drawer.style.transition = "none"; drawer.classList.add("is-on"); renderCart();
    requestAnimationFrame(() => (drawer.style.transition = ""));
  });

  // ---------- checkout ----------
  let ship = 1500;
  function renderSummary() {
    const lines = cart.length ? cart : [
      { name: "Rich Fruity Christmas Cake", sub: "8″ round", price: 28000, img: "img/cake-round.webp", qty: 1 },
      { name: "Santa 4 Friends", sub: "", price: 75000, img: "img/hamper-friends.webp", qty: 1 },
    ];
    const sub = lines.reduce((s, l) => s + l.qty * l.price, 0);
    $("#sumLines").innerHTML = lines.map((l) => `<li><img src="${l.img}" alt=""><span>${l.qty} × ${l.name}${l.sub ? ", " + l.sub : ""}</span><span class="num">${naira(l.qty * l.price)}</span></li>`).join("");
    $("#sumSub").textContent = naira(sub);
    $("#sumShip").textContent = ship ? naira(ship) : "Free";
    $("#sumShipLabel").textContent = ship ? "Delivery (4.2 km)" : "Pickup";
    $("#sumTotal").textContent = naira(sub + ship);
    $("#payBtn").textContent = "Pay " + naira(sub + ship);
  }
  function seg(el, fn) {
    $$("button", el).forEach((b) => b.addEventListener("click", () => {
      el.dataset.on = b.dataset.v;
      $$("button", el).forEach((x) => x.setAttribute("aria-pressed", String(x === b)));
      fn(b.dataset.v === "1");
    }));
  }
  seg($("#giftSeg"), (gift) => $("#giftFields").classList.toggle("is-open", gift));
  seg($("#shipSeg"), (pickup) => {
    $("#shipFields").classList.toggle("is-open", !pickup);
    $("#dateLabel").textContent = pickup ? "Pickup date" : "Delivery date";
    ship = pickup ? 0 : 1500; renderSummary();
  });
  const msg = $("#c-msg"), preview = $("#c-preview");
  const syncMsg = () => { preview.textContent = msg.value || "Your message appears here."; $("#c-left").textContent = 200 - msg.value.length; };
  msg.addEventListener("input", syncMsg); syncMsg();
  $$(".day").forEach((d) => d.addEventListener("click", () => $$(".day").forEach((x) => x.setAttribute("aria-checked", String(x === d)))));
  $("#checkoutForm").addEventListener("submit", (e) => { e.preventDefault(); location.hash = "confirmed"; });

  route();
  renderCart();
  lights();
})();
