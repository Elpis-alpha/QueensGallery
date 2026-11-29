(() => {
  const $ = (s, r = document) => r.querySelector(s);
  const $$ = (s, r = document) => [...r.querySelectorAll(s)];
  const root = document.documentElement;
  const naira = (n) => "₦" + n.toLocaleString("en-NG");
  const clamp = (v, a, b) => Math.min(b, Math.max(a, v)), lerp = (a, b, t) => a + (b - a) * t;
  const reduce = matchMedia("(prefers-reduced-motion: reduce)");
  const saved = { get(k) { try { return localStorage.getItem(k); } catch { return null; } }, set(k, v) { try { localStorage.setItem(k, v); } catch { /* private window */ } } };
  root.classList.add("js");

  // ---------- two lights: night and day ----------
  // First visit follows the device. The lamp button switches, and the choice is remembered.
  let mode = saved.get("qg.mode");
  if (mode !== "day" && mode !== "night") {
    const host = root.getAttribute("data-theme");
    mode = host === "light" ? "day" : host === "dark" ? "night" : matchMedia("(prefers-color-scheme: light)").matches ? "day" : "night";
  }
  function applyMode(m) {
    mode = m;
    root.setAttribute("data-mode", m);
    $$(".mode").forEach((b) => b.setAttribute("aria-label", m === "night" ? "Switch to the day look" : "Switch to the night look"));
    $$("[data-set-mode]").forEach((b) => b.setAttribute("aria-pressed", String(b.dataset.setMode === m)));
  }
  function setMode(m, from) {
    if (m === mode) return;
    saved.set("qg.mode", m);
    if (!document.startViewTransition || calm()) return applyMode(m);
    const r = from ? from.getBoundingClientRect() : { left: innerWidth - 60, top: 60, width: 0, height: 0 };
    root.style.setProperty("--vx", r.left + r.width / 2 + "px");
    root.style.setProperty("--vy", r.top + r.height / 2 + "px");
    root.classList.add("vt-mode");
    document.startViewTransition(() => applyMode(m)).finished.finally(() => root.classList.remove("vt-mode"));
  }
  document.addEventListener("click", (e) => {
    const b = e.target.closest(".mode"); if (b) setMode(mode === "night" ? "day" : "night", b);
    const s = e.target.closest("[data-set-mode]"); if (s) setMode(s.dataset.setMode, s);
    const f = e.target.closest("[data-set-fx]"); if (f) setFx(f.dataset.setFx);
  });

  // ---------- effects: full, or lite for slow phones, data saver and reduced motion ----------
  const nav = navigator;
  let fx = reduce.matches || nav.connection?.saveData || (nav.deviceMemory && nav.deviceMemory <= 2) || (nav.hardwareConcurrency && nav.hardwareConcurrency <= 2) ? "lite" : "full";
  const calm = () => reduce.matches || fx === "lite";
  function setFx(v) {
    fx = v;
    root.setAttribute("data-fx", v);
    $$("[data-set-fx]").forEach((b) => b.setAttribute("aria-pressed", String(b.dataset.setFx === v)));
    configure();
  }

  // ---------- screens ----------
  const VIEWS = ["shop", "checkout", "confirmed", "orders", "how"];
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
      configure(); syncBar();
    };
    if (!instant && !calm() && document.startViewTransition) document.startViewTransition(swap);
    else swap();
  }
  function route() {
    const h = location.hash.slice(1);
    if (SECTIONS.includes(h)) {
      show("shop", true);
      requestAnimationFrame(() => $("#" + h)?.scrollIntoView({ behavior: calm() ? "auto" : "smooth" }));
    } else show(VIEWS.includes(h) ? h : "shop", !current);
  }
  addEventListener("hashchange", route);
  document.addEventListener("click", (e) => {
    const a = e.target.closest("a[data-scroll]");
    if (!a) return;
    e.preventDefault();
    $(a.getAttribute("href"))?.scrollIntoView({ behavior: calm() ? "auto" : "smooth" });
  });
  addEventListener("scroll", () => { const s = scrollY > 36; $$("[data-head]").forEach((h) => h.classList.toggle("is-stuck", s)); }, { passive: true });

  // ---------- photos fade in; a failed photo shows the brand colour, never a broken icon ----------
  function watchImg(img) {
    const box = img.closest(".ph, .cake__img");
    const ok = () => box.classList.add("is-in"), bad = () => box.classList.add("is-off");
    if (img.complete) (img.naturalWidth ? ok : bad)();
    else { img.addEventListener("load", ok, { once: true }); img.addEventListener("error", bad, { once: true }); }
  }
  $$(".ph > img, .cake__img > .roundimg").forEach(watchImg);

  // ---------- things arrive once as they come into view ----------
  const seen = "IntersectionObserver" in window ? new IntersectionObserver((es) => es.forEach((e) => { if (e.isIntersecting) { e.target.classList.add("is-seen"); seen.unobserve(e.target); } }), { threshold: 0.12 }) : null;
  $$(".rise, .seen").forEach((el) => (seen ? seen.observe(el) : el.classList.add("is-seen")));

  // ---------- the room: the lamp, the travelling cake, the dust ----------
  const room = $("#entrance"), lamp = $("#lamp"), cake = $("#cake"), heroSlot = $("#heroSlot"), slot = $("#plinthSlot"), h1 = $("#heroH1"), roundImg = $("#cakeRound"), dimEl = $("#dim");
  const lit = matchMedia("(hover: hover) and (min-width: 900px)");
  let live = false, travel = false, M = null, sizeScale = 1, shown = 1, loaf = false;
  let L = null, ptr = null, ptrAt = -1e9, tx = 0, ty = 0, raf = 0, onScreen = true;

  function measure() {
    const rr = room.getBoundingClientRect(), ox = rr.left + scrollX, oy = rr.top + scrollY;
    const rect = (el) => { const b = el.getBoundingClientRect(); return { x: b.left + scrollX - ox, y: b.top + scrollY - oy, w: b.width }; };
    M = { oy, S: rect(slot), H: heroSlot.offsetParent ? rect(heroSlot) : null, T: rect(h1) };
  }
  function configure() {
    if (current !== "shop") return stop();
    live = fx === "full" && !reduce.matches;
    travel = live && innerWidth >= 900;
    room.classList.toggle("is-travel", travel);
    cake.classList.toggle("is-live", live);
    measure();
    if (live) return start();
    // lite: nothing runs. The cake sits in the size picker, the lamp sits on the cake.
    stop();
    dimEl.classList.remove("is-wait");
    const at = M.H || M.S;
    cake.style.transform = `scale(${sizeScale})`;
    cake.style.removeProperty("--tx"); cake.style.removeProperty("--ty");
    roundImg.style.transform = "";
    lamp.style.transform = `translate3d(${at.x + at.w / 2}px, ${at.y + at.w / 2}px, 0)`;
  }
  function start() { if (!raf && onScreen && !document.hidden) { gPrev = 0; raf = requestAnimationFrame(frame); } }
  function stop() { cancelAnimationFrame(raf); raf = 0; }
  if ("IntersectionObserver" in window) new IntersectionObserver((es) => { onScreen = es[0].isIntersecting; if (live && onScreen) start(); else stop(); }).observe(room);
  document.addEventListener("visibilitychange", () => (document.hidden ? stop() : live && start()));

  function frame(now) {
    raf = requestAnimationFrame(frame);
    const sy = scrollY, S = M.S;
    // where the cake is: in the hero at the top of the page, in the size picker once you reach it
    let e = 1;
    if (travel && M.H) {
      const end = Math.max(1, M.oy + S.y + S.w / 2 - innerHeight / 2), t = clamp(sy / end, 0, 1);
      e = t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2;
    }
    shown = Math.abs(shown - sizeScale) < 0.002 ? sizeScale : lerp(shown, sizeScale, 0.16);
    let w = S.w * shown, x = S.x + (S.w - w) / 2, y = S.y + (S.w - w) / 2;
    if (travel && M.H) { x = lerp(M.H.x, x, e); y = lerp(M.H.y, y, e); w = lerp(M.H.w, w, e); }
    dimEl.classList.toggle("is-wait", e < 0.97); // the size label appears only once the cake has landed, so the cake never crosses it
    cake.style.transform = `translate3d(${(x - S.x).toFixed(1)}px, ${(y - S.y).toFixed(1)}px, 0) scale(${(w / S.w).toFixed(4)})`;
    if (!loaf) roundImg.style.transform = `rotate(${(sy * 0.08).toFixed(2)}deg)`;
    // the lamp: follows the pointer for a moment, otherwise drifts over the cake
    const cx = x + w / 2, cy = y + w / 2;
    let gx = cx + Math.sin(now / 2300) * w * 0.18, gy = cy - w * 0.1 + Math.cos(now / 3100) * w * 0.1;
    if (ptr && now - ptrAt < 2600) { gx = ptr.x; gy = ptr.y; }
    if (!L) L = { x: gx, y: gy };
    L.x = lerp(L.x, gx, 0.07); L.y = lerp(L.y, gy, 0.07);
    lamp.style.transform = `translate3d(${L.x.toFixed(1)}px, ${L.y.toFixed(1)}px, 0)`;
    tx = lerp(tx, clamp((L.x - cx) / w, -1, 1), 0.1); ty = lerp(ty, clamp((L.y - cy) / w, -1, 1), 0.1);
    cake.style.setProperty("--tx", tx.toFixed(3)); cake.style.setProperty("--ty", ty.toFixed(3));
    if (lit.matches) { h1.style.setProperty("--hx", Math.round(L.x - M.T.x) + "px"); h1.style.setProperty("--hy", Math.round(L.y - M.T.y) + "px"); }
    motes(now);
    guard(now);
  }
  room.addEventListener("pointermove", (e) => { if (!live) return; const r = room.getBoundingClientRect(); ptr = { x: e.clientX - r.left, y: e.clientY - r.top }; ptrAt = performance.now(); }, { passive: true });
  let rt; addEventListener("resize", () => { clearTimeout(rt); rt = setTimeout(configure, 150); });
  addEventListener("load", configure);
  document.fonts?.ready.then(configure);

  // If the page cannot keep up, switch to the lite version by itself (measured once, after the intro).
  let gStart = 0, gPrev = 0, gN = 0, gSum = 0, gDone = false;
  function guard(now) {
    if (gDone) return;
    if (!gStart) gStart = now;
    if (now - gStart < 1800 || !gPrev) { gPrev = now; return; }
    const d = now - gPrev; gPrev = now;
    if (d <= 0 || d > 250) return; // the first frame after a pause is not a slow frame
    gSum += d;
    if (++gN >= 50) { gDone = true; if (gSum / gN > 30) setFx("lite"); }
  }

  const cv = $("#motes"), ctx = cv.getContext("2d"); let dust = [];
  function motes(now) {
    const w = cv.clientWidth, h = cv.clientHeight; if (!w) return;
    if (cv.width !== w || cv.height !== h) { cv.width = w; cv.height = h; dust = Array.from({ length: Math.min(70, Math.round(w / 22)) }, () => ({ x: Math.random() * w, y: Math.random() * h, r: 0.5 + Math.random() * 1.6, s: 0.08 + Math.random() * 0.25, p: Math.random() * 6 })); }
    ctx.clearRect(0, 0, w, h);
    const c = cv.getBoundingClientRect(), r = room.getBoundingClientRect(), lx = L.x + r.left - c.left, ly = L.y + r.top - c.top, R = Math.min(w, h) * 0.55;
    ctx.fillStyle = mode === "day" ? "#a8842f" : "#fff6cf";
    for (const d of dust) {
      d.y -= d.s; d.x += Math.sin(now / 1600 + d.p) * 0.16; if (d.y < -4) { d.y = h + 4; d.x = Math.random() * w; }
      const glow = 1 - Math.hypot(d.x - lx, d.y - ly) / R;
      if (glow <= 0.02) continue;
      ctx.globalAlpha = glow * (0.45 + 0.35 * Math.sin(now / 700 + d.p)); ctx.beginPath(); ctx.arc(d.x, d.y, d.r, 0, 6.3); ctx.fill();
    }
  }

  // ---------- catalogue, sizes and cart ----------
  const SIZES = {
    loaf: { label: "Loaf", price: 10000, s: 0.74, dim: "", img: "img/loaf-320.webp" },
    "6in": { label: "6″ round", price: 20000, s: 0.75, dim: "6 inches across", img: "img/cake-480.webp" },
    "8in": { label: "8″ round", price: 28000, s: 1, dim: "8 inches across", img: "img/cake-480.webp" },
  };
  const HAMPERS = {
    family: { name: "Santa 4 Family", price: 150000, img: "img/hamper-family-400.webp" },
    friends: { name: "Santa 4 Friends", price: 75000, img: "img/hamper-friends-400.webp" },
  };
  let size = "8in";
  const cart = []; // { key, name, sub, price, img, qty }
  const priceEl = $("#cakePrice");
  $$(".opt").forEach((b) => b.addEventListener("click", () => {
    if (b.dataset.size === size) return;
    size = b.dataset.size;
    const s = SIZES[size];
    $$(".opt").forEach((x) => x.setAttribute("aria-checked", String(x === b)));
    sizeScale = s.s; loaf = size === "loaf";
    cake.classList.toggle("is-loaf", loaf);
    if (loaf) roundImg.style.transform = "";
    if (s.dim) dimEl.textContent = s.dim;
    dimEl.classList.toggle("is-off", loaf);
    dimEl.style.setProperty("--s", s.s);
    priceEl.innerHTML = `<span class="naira">₦</span>${s.price.toLocaleString("en-NG")}`;
    priceEl.classList.remove("is-in"); void priceEl.offsetWidth; priceEl.classList.add("is-in");
    if (!live) cake.style.transform = `scale(${sizeScale})`;
  }));

  $$("[data-inside]").forEach((b) => b.addEventListener("click", () => {
    const box = b.closest(".hamper__body").querySelector(".inside"), open = box.classList.toggle("is-open");
    b.setAttribute("aria-expanded", String(open));
    b.dataset.more = b.dataset.more || b.textContent;
    b.textContent = open ? "Hide the list" : b.dataset.more;
  }));

  const fab = $("#fab"), toast = $("#toast"), TICK = '<svg class="ico" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.6" stroke-linecap="round" stroke-linejoin="round"><path d="m5 12.5 4.5 4.5L19 7.5"/></svg>';
  let toastT;
  $$("[data-add]").forEach((b) => b.addEventListener("click", () => {
    const id = b.dataset.add;
    const item = id === "cake"
      ? { key: "cake-" + size, name: "Rich Fruity Christmas Cake", sub: SIZES[size].label, price: SIZES[size].price, img: SIZES[size].img }
      : { key: id, name: HAMPERS[id].name, sub: "", price: HAMPERS[id].price, img: HAMPERS[id].img };
    const hit = cart.find((l) => l.key === item.key);
    if (hit) hit.qty++; else cart.push({ ...item, qty: 1 });
    renderCart();
    b.classList.add("is-added"); b.innerHTML = "Added " + TICK;
    setTimeout(() => { b.classList.remove("is-added"); b.textContent = "Add to cart"; }, 1500);
    fly(b, item.img);
    $("#toastText").innerHTML = `Added <b>${item.name}${item.sub ? ", " + item.sub : ""}</b>`;
    toast.classList.add("is-on");
    clearTimeout(toastT); toastT = setTimeout(() => toast.classList.remove("is-on"), 3200);
  }));
  function fly(from, src) {
    if (calm() || !from.animate) return bump();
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
  function bump() { [fab, ...$$(".cart-btn .count")].forEach((el) => { el.classList.remove("is-bump"); void el.offsetWidth; el.classList.add("is-bump"); }); }

  const drawer = $("#drawer"), scrim = $("#scrim");
  function openCart() { drawer.classList.add("is-on", "is-fresh"); scrim.classList.add("is-on"); drawer.setAttribute("aria-hidden", "false"); toast.classList.remove("is-on"); renderCart(); setTimeout(() => drawer.classList.remove("is-fresh"), 700); }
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
    $("#cartLines").innerHTML = cart.map((l, i) => `<li class="line" style="--i:${i}"><img src="${l.img}" alt=""><div><p class="line__name">${l.name}</p>${l.sub ? `<p class="small muted">${l.sub}</p>` : ""}<div class="line__row"><div class="qty"><button data-q="-1" data-k="${l.key}" aria-label="One fewer">−</button><span>${l.qty}</span><button data-q="1" data-k="${l.key}" aria-label="One more">+</button></div><b class="num">${naira(l.qty * l.price)}</b></div></div></li>`).join("");
  }
  $("#cartLines").addEventListener("click", (e) => {
    const b = e.target.closest("[data-q]"); if (!b) return;
    const i = cart.findIndex((l) => l.key === b.dataset.k); cart[i].qty += +b.dataset.q; if (cart[i].qty < 1) cart.splice(i, 1);
    renderCart();
  });

  // ---------- checkout ----------
  let ship = 1500;
  function renderSummary() {
    const lines = cart.length ? cart : [
      { name: "Rich Fruity Christmas Cake", sub: "8″ round", price: 28000, img: "img/cake-480.webp", qty: 1 },
      { name: "Santa 4 Friends", sub: "", price: 75000, img: "img/hamper-friends-400.webp", qty: 1 },
    ];
    const sub = lines.reduce((s, l) => s + l.qty * l.price, 0);
    $("#sumLines").innerHTML = lines.map((l) => `<li class="sk"><img src="${l.img}" alt=""><span>${l.qty} × ${l.name}${l.sub ? ", " + l.sub : ""}</span><span class="num">${naira(l.qty * l.price)}</span></li>`).join("");
    $("#sumSub").textContent = naira(sub);
    $("#sumShip").textContent = ship ? naira(ship) : "Free";
    $("#sumShipLabel").textContent = ship ? "Delivery (4.2 km)" : "Pickup";
    $("#sumTotal").textContent = $("#barTotal").textContent = naira(sub + ship);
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

  // Errors show under each field, all at once. Pay shows it is working, and cannot be pressed twice.
  const form = $("#checkoutForm"), payBtn = $("#payBtn"), barPay = $("#barPay");
  form.addEventListener("input", (e) => { const f = e.target.closest(".field.is-bad"); if (f && e.target.value.trim()) f.classList.remove("is-bad"); });
  form.addEventListener("submit", (e) => {
    e.preventDefault();
    const bad = $$("[data-need]", form).filter((i) => !i.value.trim() && !i.closest(".reveal:not(.is-open)"));
    $$(".field.is-bad", form).forEach((f) => f.classList.remove("is-bad"));
    bad.forEach((i) => { const f = i.closest(".field"); f.querySelector(".err").textContent = i.dataset.need; void f.offsetWidth; f.classList.add("is-bad"); });
    $("#formNote").classList.toggle("is-on", bad.length > 0);
    if (bad.length) { bad[0].scrollIntoView({ behavior: calm() ? "auto" : "smooth", block: "center" }); bad[0].focus({ preventScroll: true }); return; }
    const label = payBtn.textContent;
    [payBtn, barPay].forEach((b) => { b.classList.add("is-busy"); b.setAttribute("aria-busy", "true"); b.innerHTML = '<i class="spin"></i>Opening secure payment'; });
    setTimeout(() => { payBtn.classList.remove("is-busy"); barPay.classList.remove("is-busy"); payBtn.textContent = label; barPay.textContent = "Pay"; location.hash = "confirmed"; }, 1500);
  });
  // On phones the total and Pay stay within reach, except while the keyboard is open or the real Pay button is on screen.
  // "Keyboard open" is read from the visual viewport, not from focus: on Android a field keeps focus after the keyboard closes.
  let payOnScreen = false;
  const vv = window.visualViewport, keyboardOpen = () => !!vv && vv.height < innerHeight - 120;
  function syncBar() { $("#payBar").classList.toggle("is-on", current === "checkout" && !payOnScreen && !keyboardOpen()); }
  if ("IntersectionObserver" in window) new IntersectionObserver((es) => { payOnScreen = es[0].isIntersecting; syncBar(); }).observe(payBtn);
  vv?.addEventListener("resize", syncBar);

  // ---------- preview only: replay a screen as it loads on a slow connection; show the offline notice ----------
  $$(".opt, .buy .price, .hamper__body h3, .hamper__body > p, .hamper__body .link, .stat b, .ocard > *, .summary .row .num, .ticket .summary li, .ticket__ref b, .facts dd, .dhead h2, .detail .row").forEach((el) => el.classList.add("sk"));
  const slowBtn = $("#slowBtn"); let slowT;
  slowBtn.addEventListener("click", () => {
    const v = $(".view.is-on");
    clearTimeout(slowT);
    v.classList.add("is-loading"); slowBtn.classList.add("is-on"); $("#map").classList.add("is-loading");
    $$(".ph, .cake__img", v).forEach((b, i) => { b.classList.remove("is-in"); setTimeout(() => b.classList.add("is-in"), 1500 + i * 420); });
    slowT = setTimeout(() => { v.classList.remove("is-loading"); slowBtn.classList.remove("is-on"); $("#map").classList.remove("is-loading"); }, 2600);
  });
  const off = $("#offline"); let offT;
  $("#offlineBtn").addEventListener("click", () => { off.classList.add("is-on"); clearTimeout(offT); offT = setTimeout(() => off.classList.remove("is-on"), 5000); });
  addEventListener("offline", () => off.classList.add("is-on"));
  addEventListener("online", () => off.classList.remove("is-on"));

  // ---------- go ----------
  applyMode(mode);
  root.setAttribute("data-fx", fx);
  $$("[data-set-fx]").forEach((b) => b.setAttribute("aria-pressed", String(b.dataset.setFx === fx)));
  route();
  renderCart();
  // The lights come on: once per page load here; once per session on the live site.
  if (current === "shop" && !calm()) { root.classList.add("intro"); setTimeout(() => root.classList.remove("intro"), 2600); }
})();
