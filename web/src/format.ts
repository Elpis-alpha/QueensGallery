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
