import { createContext, useContext, useEffect, useState, type ReactNode } from "react";
import {
  DEFAULT_DELIVERY, DEFAULT_PRODUCTS, SAMPLE_ORDERS,
  type DeliverySettings, type Order, type OrderStatus, type Product,
} from "./data";

// Demo-only state, kept in the browser so an order placed in the shop shows up in the admin.
// Bump the version when a shape changes so old browsers start from the new samples.
const KEYS = {
  products: "qg.v4.products", orders: "qg.v4.orders", cart: "qg.v4.cart",
  delivery: "qg.v4.delivery", admin: "qg.v4.admin",
};

function load<T>(key: string, fallback: T, storage: () => Storage = () => localStorage): T {
  try {
    const raw = storage().getItem(key);
    return raw ? (JSON.parse(raw) as T) : fallback;
  } catch {
    return fallback;
  }
}

function save(key: string, value: unknown, storage: () => Storage = () => localStorage): boolean {
  try {
    storage().setItem(key, JSON.stringify(value));
    return true;
  } catch {
    return false;
  }
}

export interface CartLine {
  productId: string;
  optionId: string;
  qty: number;
}

interface Store {
  products: Product[];
  saveProduct: (p: Product) => boolean;
  delivery: DeliverySettings;
  saveDelivery: (d: DeliverySettings) => void;
  cart: CartLine[];
  addToCart: (productId: string, optionId: string, qty?: number) => void;
  setQty: (productId: string, optionId: string, qty: number) => void;
  clearCart: () => void;
  cartOpen: boolean;
  lastAdded: { n: number; text: string } | null; // drives the "Added to cart" toast
  setCartOpen: (open: boolean) => void;
  orders: Order[];
  placeOrder: (o: Omit<Order, "ref" | "createdAt" | "status">) => Order;
  setOrderStatus: (ref: string, status: OrderStatus) => void;
  isAdmin: boolean;
  setAdmin: (v: boolean) => void;
  resetDemo: () => void;
}

const Ctx = createContext<Store | null>(null);

export function StoreProvider({ children }: { children: ReactNode }) {
  const [products, setProducts] = useState<Product[]>(() => load(KEYS.products, DEFAULT_PRODUCTS));
  const [orders, setOrders] = useState<Order[]>(() => load(KEYS.orders, SAMPLE_ORDERS));
  const [delivery, setDelivery] = useState<DeliverySettings>(() => load(KEYS.delivery, DEFAULT_DELIVERY));
  const [cart, setCart] = useState<CartLine[]>(() => load(KEYS.cart, []));
  const [cartOpen, setCartOpen] = useState(false);
  const [lastAdded, setLastAdded] = useState<Store["lastAdded"]>(null);
  const [isAdmin, setIsAdmin] = useState<boolean>(() => load(KEYS.admin, false, () => sessionStorage));

  useEffect(() => void save(KEYS.orders, orders), [orders]);
  useEffect(() => void save(KEYS.cart, cart), [cart]);
  useEffect(() => void save(KEYS.delivery, delivery), [delivery]);

  const saveProduct = (p: Product) => {
    const next = products.some((x) => x.id === p.id)
      ? products.map((x) => (x.id === p.id ? p : x))
      : [...products, p];
    // A large photo can exceed browser storage; keep it for this visit anyway.
    const stored = save(KEYS.products, next);
    setProducts(next);
    return stored;
  };

  const addToCart = (productId: string, optionId: string, qty = 1) => {
    setCart((c) => {
      const hit = c.find((l) => l.productId === productId && l.optionId === optionId);
      return hit
        ? c.map((l) => (l === hit ? { ...l, qty: l.qty + qty } : l))
        : [...c, { productId, optionId, qty }];
    });
    // Stay on the page: the toast and the cart badges confirm it; the drawer opens only on request.
    const product = products.find((p) => p.id === productId);
    const option = product?.options.find((o) => o.id === optionId);
    if (product) {
      const text = product.name + (option && product.options.length > 1 ? `, ${option.label}` : "");
      setLastAdded((prev) => ({ n: (prev?.n ?? 0) + 1, text }));
    }
  };

  const setQty = (productId: string, optionId: string, qty: number) =>
    setCart((c) =>
      qty <= 0
        ? c.filter((l) => !(l.productId === productId && l.optionId === optionId))
        : c.map((l) => (l.productId === productId && l.optionId === optionId ? { ...l, qty } : l)),
    );

  const placeOrder: Store["placeOrder"] = (o) => {
    const order: Order = {
      ...o,
      ref: "QG-" + Math.floor(25000 + Math.random() * 9000),
      createdAt: new Date().toISOString(),
      status: "Paid",
    };
    setOrders((list) => [order, ...list]);
    setCart([]);
    return order;
  };

  const setOrderStatus = (ref: string, status: OrderStatus) =>
    setOrders((list) => list.map((o) => (o.ref === ref ? { ...o, status } : o)));

  const setAdmin = (v: boolean) => {
    save(KEYS.admin, v, () => sessionStorage);
    setIsAdmin(v);
  };

  const resetDemo = () => {
    try {
      Object.values(KEYS).forEach((k) => localStorage.removeItem(k));
    } catch {
      /* storage unavailable: state below still resets */
    }
    setProducts(DEFAULT_PRODUCTS);
    setOrders(SAMPLE_ORDERS);
    setDelivery(DEFAULT_DELIVERY);
    setCart([]);
  };

  return (
    <Ctx.Provider
      value={{
        products, saveProduct, delivery, saveDelivery: setDelivery, cart, addToCart, setQty, clearCart: () => setCart([]),
        cartOpen, setCartOpen, lastAdded, orders, placeOrder, setOrderStatus, isAdmin, setAdmin, resetDemo,
      }}
    >
      {children}
    </Ctx.Provider>
  );
}

export function useStore() {
  const s = useContext(Ctx);
  if (!s) throw new Error("useStore outside StoreProvider");
  return s;
}

// Cart lines joined with their product and option, skipping anything since removed or hidden.
export function useCartDetails() {
  const { cart, products } = useStore();
  const lines = cart.flatMap((l) => {
    const product = products.find((p) => p.id === l.productId && p.visible);
    const option = product?.options.find((o) => o.id === l.optionId);
    return product && option ? [{ ...l, product, option, lineTotal: option.price * l.qty }] : [];
  });
  const subtotal = lines.reduce((s, l) => s + l.lineTotal, 0);
  const count = lines.reduce((s, l) => s + l.qty, 0);
  return { lines, subtotal, count };
}
