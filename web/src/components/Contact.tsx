import type { ReactNode } from "react";
import { showPhone, waLink } from "../phone";
import { useStore } from "../store";

export function useContact() {
  return useStore().delivery.contact;
}

// "WhatsApp us" wherever buyers might need help. Until the owner adds her number in Settings,
// it renders as plain text so the demo still shows where it goes.
export function WhatsAppUs({ text, children = "WhatsApp us", className = "" }: { text?: string; children?: ReactNode; className?: string }) {
  const { whatsapp } = useContact();
  const href = whatsapp ? waLink(whatsapp, text) : null;
  if (!href) return <span className={`wa-link wa-link--pending ${className}`} title="The shop's WhatsApp number goes here">{children}</span>;
  return <a className={`wa-link ${className}`} href={href} target="_blank" rel="noreferrer">{children}</a>;
}

export function ContactLines() {
  const { whatsapp, phone, instagram } = useContact();
  if (!whatsapp && !phone && !instagram) return <p className="muted">Questions about an order? WhatsApp or call us. (Contact details to come.)</p>;
  return (
    <p className="contact-lines">
      {whatsapp && <WhatsAppUs>WhatsApp {showPhone(whatsapp)}</WhatsAppUs>}
      {phone && <a href={`tel:${phone}`}>Call {showPhone(phone)}</a>}
      {instagram && <a href={`https://instagram.com/${instagram}`} target="_blank" rel="noreferrer">Instagram @{instagram}</a>}
    </p>
  );
}
