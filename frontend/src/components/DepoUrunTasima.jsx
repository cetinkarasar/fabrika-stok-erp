import React, { useCallback, useEffect, useMemo, useState } from "react";
import { Link } from "react-router-dom";
import axiosClient from "../api/axiosClient";
import { API_BASE_URL, endpoints } from "../api/endpoints";
import { useToast } from "../context/ToastContext";

const nf = new Intl.NumberFormat("tr-TR");

export default function DepoUrunTasima() {
  const { showToast } = useToast();
  const [depolar, setDepolar] = useState([]);
  const [urunler, setUrunler] = useState([]);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");
  const [depoId, setDepoId] = useState("");
  const [urunId, setUrunId] = useState("");
  const [miktar, setMiktar] = useState("");
  const [sonucDepo, setSonucDepo] = useState(null);

  const load = useCallback(async () => {
    try {
      setLoading(true);
      setError("");
      const [dRes, uRes] = await Promise.all([
        axiosClient.get(endpoints.depolar),
        axiosClient.get(endpoints.urunler),
      ]);
      setDepolar(Array.isArray(dRes.data) ? dRes.data : []);
      setUrunler(Array.isArray(uRes.data) ? uRes.data : []);
    } catch (err) {
      setError(err?.response?.data?.message || err?.message || "Veriler yüklenemedi.");
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  const secilenDepo = useMemo(() => depolar.find((d) => String(d.id) === String(depoId)), [depolar, depoId]);
  const secilenUrun = useMemo(() => urunler.find((u) => String(u.id) === String(urunId)), [urunler, urunId]);

  async function handleSubmit(e) {
    e.preventDefault();
    const did = depoId === "" ? null : Number(depoId);
    const uid = urunId === "" ? null : Number(urunId);
    const m = miktar === "" ? 0 : Number(miktar);
    if (!did) {
      showToast("Depo seçin.", "error");
      return;
    }
    if (!uid) {
      showToast("Ürün seçin.", "error");
      return;
    }
    if (!Number.isFinite(m) || m <= 0) {
      showToast("Miktar sıfırdan büyük olmalıdır.", "error");
      return;
    }
    const eldeki = secilenUrun?.mevcutStok ?? 0;
    if (m > eldeki) {
      showToast(`Yetersiz genel stok. Mevcut: ${nf.format(eldeki)}`, "error");
      return;
    }
    try {
      setSubmitting(true);
      const { data } = await axiosClient.post(endpoints.depoUrunTasima(did), {
        urunId: uid,
        miktar: m,
      });
      setSonucDepo(data);
      showToast("Ürün depoya taşındı. Doluluk güncellendi.", "success");
      await load();
      setMiktar("");
    } catch (err) {
      showToast(err?.response?.data?.message || err?.message || "İşlem başarısız.", "error");
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="urun-page">
      <div className="urun-page__head">
        <h1 className="urun-page__title">Depoya ürün taşıma</h1>
        <Link to="/depolar" className="btn btn--ghost">
          ← Depo listesi
        </Link>
      </div>

      <p className="tasima-intro">
        Ürünün <strong>genel stok</strong> (ürün kartındaki mevcut stok) miktarı düşer; seçilen depodaki aynı ürün miktarı ve depo doluluk oranı buna göre artar.
      </p>

      <p className="urun-page__api-hint" title="API">
        POST {API_BASE_URL}
        {endpoints.depoUrunTasima(":depoId")}
      </p>

      {loading && <div className="state state--loading">Yükleniyor…</div>}
      {!loading && error && <div className="state state--error">{error}</div>}

      {!loading && !error && (
        <section className="card card--search tasima-form-card">
          <form onSubmit={handleSubmit} className="tasima-form">
            <label className="field">
              <span>Hedef depo</span>
              <select value={depoId} onChange={(e) => setDepoId(e.target.value)} required>
                <option value="">Depo seçin</option>
                {depolar.map((d) => (
                  <option key={d.id} value={d.id}>
                    {d.depoAdi} (ID: {d.id}
                    {d.kapasite != null ? `, kapasite ${nf.format(d.kapasite)}` : ""})
                  </option>
                ))}
              </select>
            </label>

            {secilenDepo && (
              <div className="tasima-depo-ozet">
                <span>
                  Mevcut doluluk: <strong className="mono">{nf.format(secilenDepo.mevcutDoluluk ?? 0)}</strong> birim
                  {secilenDepo.kapasite != null && (
                    <>
                      {" "}
                      / {nf.format(secilenDepo.kapasite)} kapasite
                      {secilenDepo.dolulukYuzdesi != null && (
                        <span className="tasima-pct"> ({secilenDepo.dolulukYuzdesi}% dolu)</span>
                      )}
                    </>
                  )}
                </span>
                {secilenDepo.dolulukYuzdesi != null && (
                  <div className="occ-bar tasima-occ-preview" aria-hidden>
                    <div className="occ-bar__fill" style={{ width: `${Math.min(100, secilenDepo.dolulukYuzdesi)}%` }} />
                  </div>
                )}
              </div>
            )}

            <label className="field">
              <span>Ürün</span>
              <select value={urunId} onChange={(e) => setUrunId(e.target.value)} required>
                <option value="">Ürün seçin</option>
                {urunler.map((u) => (
                  <option key={u.id} value={u.id}>
                    {u.urunAdi} — genel stok: {nf.format(u.mevcutStok ?? 0)} {u.birim || "Adet"}
                  </option>
                ))}
              </select>
            </label>

            <label className="field">
              <span>Taşınacak miktar</span>
              <input
                type="number"
                min={1}
                value={miktar}
                onChange={(e) => setMiktar(e.target.value)}
                placeholder="Örn. 100"
                required
              />
            </label>

            <div className="tasima-actions">
              <button type="submit" className="btn btn--primary" disabled={submitting}>
                {submitting ? "Kaydediliyor…" : "Depoya taşı"}
              </button>
            </div>
          </form>
        </section>
      )}

      {sonucDepo && (
        <section className="card tasima-sonuc">
          <h2 className="tasima-sonuc__title">Güncel depo özeti</h2>
          <p>
            <strong>{sonucDepo.depoAdi}</strong> — doluluk:{" "}
            <span className="mono">{nf.format(sonucDepo.mevcutDoluluk ?? 0)}</span> birim
            {sonucDepo.kapasite != null && (
              <>
                {" "}
                ({sonucDepo.dolulukYuzdesi != null ? `%${sonucDepo.dolulukYuzdesi} dolu` : "kapasite tanımlı"})
              </>
            )}
          </p>
          {sonucDepo.dolulukYuzdesi != null && (
            <div className="occ-bar">
              <div className="occ-bar__fill" style={{ width: `${Math.min(100, sonucDepo.dolulukYuzdesi)}%` }} />
            </div>
          )}
        </section>
      )}
    </div>
  );
}
