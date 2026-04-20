import React, { useCallback, useEffect, useMemo, useState } from "react";
import axiosClient from "../api/axiosClient";
import { endpoints } from "../api/endpoints";
import { useAuth } from "../context/AuthContext";

const nf = new Intl.NumberFormat("tr-TR");

function normalizeText(value) {
  return String(value ?? "")
    .trim()
    .toLocaleLowerCase("tr")
    .replace(/\s+/g, " ");
}

function pickResponsibleDepolar(depolar, username) {
  const user = normalizeText(username);
  if (!user) return depolar;
  const exact = depolar.filter((d) => normalizeText(d.sorumluAdSoyad) === user);
  if (exact.length > 0) return exact;
  const partial = depolar.filter((d) => user.includes(normalizeText(d.sorumluAdSoyad)));
  return partial.length > 0 ? partial : depolar;
}

export default function DashboardPage() {
  const { username } = useAuth();
  const [depolar, setDepolar] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  const load = useCallback(async () => {
    try {
      setLoading(true);
      setError("");
      const { data } = await axiosClient.get(endpoints.depolar);
      const allDepolar = Array.isArray(data) ? data : [];
      const targetDepolar = pickResponsibleDepolar(allDepolar, username);
      setDepolar(targetDepolar);
    } catch (err) {
      setError(err?.response?.data?.message || err?.message || "Dashboard verileri yüklenemedi.");
    } finally {
      setLoading(false);
    }
  }, [username]);

  useEffect(() => {
    load();
  }, [load]);

  const totalDepo = useMemo(() => depolar.length, [depolar.length]);

  return (
    <div className="dashboard-page">
      <div className="urun-page__head">
        <h1 className="urun-page__title">Ana sayfa</h1>
      </div>

      {loading && <div className="state state--loading">Yükleniyor…</div>}
      {!loading && error && <div className="state state--error">{error}</div>}

      {!loading && !error && (
        <>
          <section className="card dashboard-alert dashboard-alert--ok">
            <h2 className="dashboard-alert__title">Depo genel görünüm</h2>
            <p className="dashboard-alert__muted">
              Bu ekranda sorumlu olduğunuz depoların doluluk oranlarını izleyebilirsiniz. Toplam depo: {nf.format(totalDepo)}.
            </p>
          </section>

          <section className="card dashboard-card">
            <h2 className="dashboard-card__title">Depo doluluk oranları</h2>
            {depolar.length === 0 ? (
              <p className="dashboard-alert__muted">Gösterilecek depo bulunamadı.</p>
            ) : (
              <div className="dashboard-occupancy">
                {depolar.map((depo) => {
                  const pct = depo.dolulukYuzdesi ?? 0;
                  const danger = pct >= 90;
                  return (
                    <div key={depo.id} className="dashboard-occupancy__row">
                      <div className="dashboard-occupancy__meta">
                        <span className="dashboard-occupancy__name">{depo.depoAdi || `Depo ${depo.id}`}</span>
                        <span className="dashboard-occupancy__nums mono">
                          {nf.format(depo.mevcutDoluluk ?? 0)}
                          {depo.kapasite != null ? ` / ${nf.format(depo.kapasite)}` : ""} ({pct}%)
                        </span>
                      </div>
                      <div className="occ-bar" role="progressbar" aria-valuenow={pct} aria-valuemin={0} aria-valuemax={100}>
                        <div
                          className={`occ-bar__fill ${danger ? "occ-bar__fill--danger" : ""}`}
                          style={{ width: `${Math.min(100, Math.max(0, pct))}%` }}
                        />
                      </div>
                    </div>
                  );
                })}
              </div>
            )}
          </section>
        </>
      )}
    </div>
  );
}
