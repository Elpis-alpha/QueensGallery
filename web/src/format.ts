export const naira = (n: number) => "₦" + n.toLocaleString("en-NG");

export const longDate = (iso: string) =>
  new Date(iso.length === 10 ? iso + "T12:00:00" : iso).toLocaleDateString("en-NG", {
    weekday: "short",
    day: "numeric",
    month: "short",
  });

export const dateTime = (iso: string) =>
  new Date(iso).toLocaleString("en-NG", { day: "numeric", month: "short", hour: "numeric", minute: "2-digit" });

// Paystack local rate: 1.5% + ₦100 (₦100 waived under ₦2,500), capped at ₦2,000.
export const paystackFee = (amount: number) =>
  Math.min(2000, Math.round(amount * 0.015 + (amount >= 2500 ? 100 : 0)));

// Dates as YYYY-MM-DD in the shop's time zone (Lagos), so "today" is her today whatever the buyer's clock says.
export const todayLagos = () => new Date().toLocaleDateString("en-CA", { timeZone: "Africa/Lagos" });

export const addDays = (iso: string, days: number) => {
  const d = new Date(iso + "T00:00:00Z");
  d.setUTCDate(d.getUTCDate() + days);
  return d.toISOString().slice(0, 10);
};

export const ordersClosed = (deadline?: string) => Boolean(deadline) && todayLagos() > deadline!;

// "₦1,000–₦3,500" across the delivery bands.
export const feeRange = (fees: number[]) => {
  if (!fees.length) return "";
  const lo = Math.min(...fees), hi = Math.max(...fees);
  return lo === hi ? naira(lo) : `${naira(lo)}–${naira(hi)}`;
};
