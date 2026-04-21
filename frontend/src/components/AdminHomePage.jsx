import React, { useCallback, useEffect, useState } from "react";
import { Link } from "react-router-dom";
import axiosClient from "../api/axiosClient";
import { endpoints } from "../api/endpoints";
import StockTrendChartCard from "./StockTrendChartCard";
const money = new Intl.NumberFormat("tr-TR", { style: "currency", currency: "TRY", maximumFractionDigits: 2 });
const nf = new Intl.NumberFormat("tr-TR");
const dt = new Intl.DateTimeFormat("tr-TR", { dateStyle: "short", timeStyle: "short" });

function isAdminSummary(data) {
  return data != null && typeof data.totalStockValue === "number";
}

function isDepoSummary(data) {
  return data != null && typeof data.pendingTasksCount === "number" && data.totalStockValue === undefined;
}

function KpiCard({ label, value, hint, variant, extra }) {
  return (
    <div className={`dashboard-kpi card${variant === "warn" ? " dashboard-kpi--warn" : ""}`}>
      <div className="dashboard-kpi__label">{label}</div>
      <div className="dashboard-kpi__value">{value}</div>
      {extra ? <div className="dashboard-kpi__extra">{extra}</div> : null}
      {hint ? <div className="dashboard-kpi__hint">{hint}</div> : null}
    </div>
  );
}

function OccupancyBar({ label, ratio }) {
  const pct = Math.round((ratio ?? 0) * 100);
  return (
    <div className="dashboard-occ">
      <div className="dashboard-occ__row">
        <span className="dashboard-occ__name">{label}</span>
        <span className="dashboard-occ__pct">{pct}%</span>
      </div>
      <div className="dashboard-occ__track" role="progressbar" aria-valuenow={pct} aria-valuemin={0} aria-valuemax={100}>
        <div className="dashboard-occ__fill" style={{ width: `${Math.min(100, pct)}%` }} />
      </div>
    </div>
  );
}

export default function AdminHomePage() {
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [payload, setPayload] = useState(null);

  const load = useCallback(async () => {
    try {
      setLoading(true);
      setError("");
      const { data } = await axiosClient.get(endpoints.dashboardSummary);
      setPayload(data);
    } catch (err) {
      const status = err?.response?.status;
      const msg =
        status === 403
          ? "Bu özet için yetkiniz yok (yalnızca yönetici veya depo sorumlusu)."
          : err?.response?.data?.message || err?.message || "Özet yüklenemedi.";
      setError(msg);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  const admin = payload && isAdminSummary(payload) ? payload : null;
  const depo = payload && isDepoSummary(payload) ? payload : null;

  return (
    <div className="dashboard-page">
      <div className="urun-page__head">
        <div>
          <h1 className="urun-page__title">Ana sayfa</h1>
          <p className="urun-page__api-hint">Veri kaynağı: {endpoints.dashboardSummary}</p>
        </div>
      </div>

      {loading ? <p className="dashboard-muted">Yükleniyor…</p> : null}

      {error ? (
        <div className="login-form__error dashboard-banner" role="alert">
          {error}{" "}
          <Link to="/urunler" className="dashboard-inline-link">
            Ürün listesine git
          </Link>
        </div>
      ) : null}

      {!loading && !error && admin ? (
        <>
          <div className="dashboard-kpi-grid">
            <KpiCard
              label="Toplam stok değeri"
              value={money.format(admin.totalStockValue ?? 0)}
              hint="Depolarda: Σ (birim fiyat × depodaki miktar); depoda kaydı olmayan ürün dahil edilmez"
            />
            <KpiCard
              label="Kritik stok uyarısı"
              value={nf.format(admin.lowStockWarningCount ?? 0)}
              extra={
                Array.isArray(admin.lowStockProductNames) && admin.lowStockProductNames.length > 0
                  ? admin.lowStockProductNames.join(" · ")
                  : null
              }
              hint="Mevcut stok, minimumun altında"
              variant={admin.lowStockWarningCount > 0 ? "warn" : undefined}
            />
          </div>
          <div className="dashboard-trend-row">
            <StockTrendChartCard />
          </div>

          <div className="dashboard-grid-2">
            <section className="card dashboard-panel">
              <h2 className="dashboard-panel__title">Depo doluluk oranı</h2>
              <p className="dashboard-panel__sub">Depo başına: toplam miktar / kapasite</p>
              {admin.warehouseOccupancy && Object.keys(admin.warehouseOccupancy).length > 0 ? (
                <div className="dashboard-occ-list">
                  {Object.entries(admin.warehouseOccupancy).map(([name, ratio]) => (
                    <OccupancyBar key={name} label={name} ratio={ratio} />
                  ))}
                </div>
              ) : (
                <p className="dashboard-muted">Kayıtlı depo yok veya doluluk hesaplanamadı.</p>
              )}
            </section>

            <section className="card dashboard-panel">
              <h2 className="dashboard-panel__title">Son sistem aktiviteleri</h2>
              <p className="dashboard-panel__sub">Audit log — son 5 kayıt</p>
              {admin.recentUserActions?.length > 0 ? (
                <div className="dashboard-table-wrap card--table">
                  <table className="data-table dashboard-audit-table">
                    <thead>
                      <tr>
                        <th>Zaman</th>
                        <th>Aktör</th>
                        <th>İşlem</th>
                        <th>Detay</th>
                      </tr>
                    </thead>
                    <tbody>
                      {admin.recentUserActions.map((row) => (
                        <tr key={row.id}>
                          <td className="dashboard-audit-time">{row.createdAt ? dt.format(new Date(row.createdAt)) : "—"}</td>
                          <td>{row.actor ?? "—"}</td>
                          <td>
                            <span className="dashboard-badge">{row.action}</span>{" "}
                            <span className="dashboard-muted">{row.entityType}</span>
                          </td>
                          <td className="dashboard-audit-detail">{row.detail ?? "—"}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              ) : (
                <p className="dashboard-muted">Henüz aktivite kaydı yok.</p>
              )}
            </section>
          </div>
        </>
      ) : null}

      {!loading && !error && depo ? (
        <div className="card dashboard-panel dashboard-panel--depo">
          <h2 className="dashboard-panel__title">Depo sorumlusu özeti</h2>
          <p className="dashboard-panel__sub">Yönetici kartları yerine rolünüze uygun özet gösteriliyor.</p>
          <div className="dashboard-kpi-grid dashboard-kpi-grid--tight">
            <KpiCard label="Onay bekleyen hareket" value={nf.format(depo.pendingTasksCount ?? 0)} />
            <KpiCard label="Son işlemleriniz" value={nf.format(depo.myRecentActions?.length ?? 0)} hint="Liste aşağıda (en fazla 5)" />
          </div>
          {depo.assignedWarehouseStatus && Object.keys(depo.assignedWarehouseStatus).length > 0 ? (
            <div className="dashboard-occ-list dashboard-occ-list--mt">
              <h3 className="dashboard-h3">Atanan depo dolulukları</h3>
              {Object.entries(depo.assignedWarehouseStatus).map(([name, ratio]) => (
                <OccupancyBar key={name} label={name} ratio={ratio} />
              ))}
            </div>
          ) : null}
          {depo.myRecentActions?.length > 0 ? (
            <div className="dashboard-table-wrap card--table dashboard-table-wrap--mt">
              <table className="data-table">
                <thead>
                  <tr>
                    <th>Tarih</th>
                    <th>Ürün</th>
                    <th>Depo</th>
                    <th>Tip</th>
                    <th>Miktar</th>
                  </tr>
                </thead>
                <tbody>
                  {depo.myRecentActions.map((row) => (
                    <tr key={row.id}>
                      <td>{row.tarih ? dt.format(new Date(row.tarih)) : "—"}</td>
                      <td>{row.urunAdi ?? "—"}</td>
                      <td>{row.depoAdi ?? "—"}</td>
                      <td>{row.hareketTipi ?? "—"}</td>
                      <td>{row.miktar != null ? nf.format(row.miktar) : "—"}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          ) : (
            <p className="dashboard-muted dashboard-muted--mt">Henüz size ait stok hareketi yok.</p>
          )}
        </div>
      ) : null}

      {!loading && !error && payload && !admin && !depo ? (
        <p className="dashboard-muted">Özet formatı tanınamadı.</p>
      ) : null}
    </div>
  );
}
