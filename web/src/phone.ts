// Phone numbers. Nigerian mobiles: 0803 123 4567, 803 123 4567, +234 803 123 4567, 2348031234567.
// Stored as +234…; shown the Nigerian way (0803 123 4567).

const digits = (raw: string) => raw.replace(/[\s\-().]/g, "");

export function ngPhone(raw: string): string | null {
  const d = digits(raw);
  if (/^\+?234[789][01]\d{8}$/.test(d)) return "+" + d.replace(/^\+/, "");
  if (/^0[789][01]\d{8}$/.test(d)) return "+234" + d.slice(1);
  if (/^[789][01]\d{8}$/.test(d)) return "+234" + d;
  return null;
}

// Nigerian, or any international number written with its country code (buyers abroad).
export function anyPhone(raw: string): string | null {
  const d = digits(raw);
  return ngPhone(d) ?? (/^\+[1-9]\d{7,14}$/.test(d) ? d : /^00[1-9]\d{7,14}$/.test(d) ? "+" + d.slice(2) : null);
}

export function showPhone(e164: string): string {
  const m = /^\+234(\d{3})(\d{3})(\d{4})$/.exec(e164);
  return m ? `0${m[1]} ${m[2]} ${m[3]}` : e164;
}

// A number already typed by a customer or saved by the owner, in any accepted form.
export const waLink = (phone: string, text?: string) => {
  const n = anyPhone(phone);
  return n ? `https://wa.me/${n.slice(1)}${text ? `?text=${encodeURIComponent(text)}` : ""}` : null;
};

// Opens WhatsApp's "send to…" picker (e.g. to forward details to the rider).
export const waShare = (text: string) => `https://wa.me/?text=${encodeURIComponent(text)}`;

// For numbers typed before validation existed (e.g. the sample orders).
export const displayPhone = (raw: string) => {
  const n = anyPhone(raw);
  return n ? showPhone(n) : raw;
};
