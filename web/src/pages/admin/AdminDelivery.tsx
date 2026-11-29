import { useState, type FormEvent } from "react";
import { MapPicker } from "../../components/MapPicker";
import type { DeliverySettings } from "../../data";
import { longDate, naira } from "../../format";
import { useStore } from "../../store";

export function AdminDelivery() {
  const { delivery, saveDelivery } = useStore();
  const [d, setD] = useState<DeliverySettings>(delivery);
  const [newDate, setNewDate] = useState("");
  const [saved, setSaved] = useState(false);
  const [error, setError] = useState("");

  const edit = (patch: Partial<DeliverySettings>) => {
    setD({ ...d, ...patch });
    setSaved(false);
  };
  const setBand = (i: number, patch: Partial<DeliverySettings["bands"][number]>) =>
    edit({ bands: d.bands.map((b, n) => (n === i ? { ...b, ...patch } : b)) });

  const sortedBands = [...d.bands].sort((a, b) => a.upToKm - b.upToKm);
  const maxKm = sortedBands.length ? sortedBands[sortedBands.length - 1].upToKm : 0;

  const submit = (e: FormEvent) => {
    e.preventDefault();
    if (!d.bands.length) return setError("Add at least one distance band, or customers can only pick up.");
    if (d.bands.some((b) => !(b.upToKm > 0))) return setError("Every band needs a distance above 0 km.");
    if (new Set(d.bands.map((b) => b.upToKm)).size !== d.bands.length) return setError("Two bands have the same distance.");
    if (!d.dates.length) return setError("Add at least one delivery date.");
    setError("");
    const clean = { ...d, bands: sortedBands, dates: [...d.dates].sort() };
    saveDelivery(clean);
    setD(clean);
    setSaved(true);
  };

  return (
    <form onSubmit={submit}>
      <div className="admin__head">
        <h1>Delivery</h1>
        <div className="admin__head-actions">
          {saved && <span className="saved">Saved</span>}
          <button className="btn btn--primary" type="submit">Save changes</button>
        </div>
      </div>
      {error && <p className="error panel" role="alert">{error}</p>}

      <div className="delivery-grid">
        <section className="panel">
          <h2>Your shop</h2>
          <p className="muted small">Delivery fees are worked out from here. Drag the pin, or tap the map, to put it exactly on your shop.</p>
          <MapPicker center={d.shop} pin={d.shop} pinLabel="Shop" radiusKm={maxKm} onPin={(p) => edit({ shop: p })} />
          <p className="muted small map-coords">{d.shop.lat.toFixed(5)}, {d.shop.lng.toFixed(5)}</p>
          <label className="field">
            <span>Pickup address (shown to customers who pick up)</span>
            <textarea rows={2} value={d.pickupAddress} onChange={(e) => edit({ pickupAddress: e.target.value })} />
          </label>
        </section>

        <div>
          <section className="panel">
            <h2>Delivery fees by distance</h2>
            <p className="muted small">Distance is measured in a straight line from the shop to the customer's pin. Anything beyond the last band is outside your delivery area.</p>
            <div className="bands">
              <div className="bands__head"><span>Up to</span><span>Fee</span><span /></div>
              {d.bands.map((b, i) => (
                <div key={i} className="band-row">
                  <div className="unit"><input type="number" min={0.5} step={0.5} value={b.upToKm} onChange={(e) => setBand(i, { upToKm: Number(e.target.value) })} aria-label="Up to km" /><span>km</span></div>
                  <div className="money"><span>&#8358;</span><input type="number" min={0} step={100} value={b.fee} onChange={(e) => setBand(i, { fee: Number(e.target.value) })} aria-label="Fee" /></div>
                  <button type="button" className="icon-btn" aria-label="Remove band" onClick={() => edit({ bands: d.bands.filter((_, n) => n !== i) })}>&times;</button>
                </div>
              ))}
            </div>
            <button type="button" className="link-btn small" onClick={() => edit({ bands: [...d.bands, { upToKm: maxKm + 5, fee: (sortedBands[sortedBands.length - 1]?.fee ?? 1000) + 1000 }] })}>+ Add a band</button>
            {sortedBands.length > 0 && (
              <p className="band-summary small">
                Customers pay {sortedBands.map((b, i) => `${naira(b.fee)} ${i === 0 ? "within" : "up to"} ${b.upToKm} km`).join(", ")}. We don't deliver beyond {maxKm} km.
              </p>
            )}
          </section>

          <section className="panel">
            <h2>Dates</h2>
            <label className="field">
              <span>Last day to order</span>
              <input type="date" value={d.deadline} onChange={(e) => edit({ deadline: e.target.value })} />
            </label>
            <div className="field">
              <span>Delivery and pickup dates customers can choose</span>
              <div className="date-chips">
                {[...d.dates].sort().map((x) => (
                  <span key={x} className="chip chip--removable">
                    {longDate(x)}
                    <button type="button" aria-label={`Remove ${longDate(x)}`} onClick={() => edit({ dates: d.dates.filter((y) => y !== x) })}>&times;</button>
                  </span>
                ))}
              </div>
              <div className="add-date">
                <input type="date" value={newDate} onChange={(e) => setNewDate(e.target.value)} aria-label="New date" />
                <button
                  type="button"
                  className="btn btn--ghost btn--sm"
                  disabled={!newDate || d.dates.includes(newDate)}
                  onClick={() => { edit({ dates: [...d.dates, newDate] }); setNewDate(""); }}
                >Add date</button>
              </div>
            </div>
          </section>
        </div>
      </div>
    </form>
  );
}
