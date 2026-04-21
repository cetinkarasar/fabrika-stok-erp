import React, { useEffect, useState } from "react";
import { Bar, BarChart, CartesianGrid, LabelList, ResponsiveContainer, Tooltip, XAxis, YAxis } from "recharts";
import axiosClient from "../api/axiosClient";
import { endpoints } from "../api/endpoints";

const nf = new Intl.NumberFormat("tr-TR");

function shortDate(isoDate) {
  if (!isoDate) return "";
  const dt = new Date(`${isoDate}T00:00:00`);
  if (Number.isNaN(dt.getTime())) return isoDate;
  return dt.toLocaleDateString("tr-TR", { day: "2-digit", month: "2-digit" });
}

export default function StockTrendChartCard() {
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [rows, setRows] = useState([]);

  useEffect(() => {
    let cancelled = false;
    (async () => {
      try {
        setLoading(true);
        setError("");
        const { data } = await axiosClient.get(endpoints.dashboardStockTrends);
        if (cancelled) return;
        const mapped = (Array.isArray(data) ? data : []).map((r) => ({
          date: r.date,
          label: shortDate(r.date),
          inQuantity: Number(r.inQuantity ?? 0),
          outQuantity: Number(r.outQuantity ?? 0),
        }));
        setRows(mapped);
      } catch (err) {
        if (!cancelled) {
          setError(err?.response?.data?.message || err?.message || "Trend verisi yuklenemedi.");
          setRows([]);
        }
      } finally {
        if (!cancelled) setLoading(false);
      }
    })();
    return () => {
      cancelled = true;
    };
  }, []);

  const hasAnyValue = rows.some((r) => r.inQuantity > 0 || r.outQuantity > 0);
  const maxValue = rows.reduce((acc, r) => Math.max(acc, r.inQuantity, r.outQuantity), 0);
  const yMax = maxValue < 10 ? 10 : undefined;

  return (
    <section className="card dashboard-panel dashboard-trend-card">
      <h2 className="dashboard-panel__title">Son 7 Gun Stok Hareketi</h2>
      <p className="dashboard-panel__sub">Gunluk giris ve cikis toplamlari</p>

      {loading ? <p className="dashboard-muted">Trend yukleniyor...</p> : null}
      {!loading && error ? <p className="dashboard-muted">{error}</p> : null}
      {!loading && !error && !hasAnyValue ? <p className="dashboard-muted">Son 7 gunde hareket bulunamadi.</p> : null}

      {!loading && !error && hasAnyValue ? (
        <>
          <div className="dashboard-trend-legend" aria-hidden>
            <span className="dashboard-trend-legend__item">
              <i className="dashboard-trend-legend__dot dashboard-trend-legend__dot--in" />
              IN
            </span>
            <span className="dashboard-trend-legend__item">
              <i className="dashboard-trend-legend__dot dashboard-trend-legend__dot--out" />
              OUT
            </span>
          </div>
          <div className="dashboard-trend-chart-wrap">
            <ResponsiveContainer width="100%" height={250}>
              <BarChart data={rows} margin={{ top: 12, right: 12, left: -18, bottom: 0 }} barCategoryGap={16}>
                <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#e2e8f0" />
                <XAxis dataKey="label" tickLine={false} axisLine={false} tick={{ fill: "#64748b", fontSize: 12 }} />
                <YAxis tickLine={false} axisLine={false} allowDecimals={false} domain={[0, yMax ?? "auto"]} tick={{ fill: "#64748b", fontSize: 12 }} />
                <Tooltip
                  formatter={(value) => nf.format(Number(value ?? 0))}
                  labelFormatter={(label, payload) => payload?.[0]?.payload?.date || label}
                />
                <Bar dataKey="inQuantity" fill="#16a34a" radius={[6, 6, 0, 0]} maxBarSize={24} minPointSize={3} isAnimationActive animationDuration={550}>
                  <LabelList dataKey="inQuantity" position="top" formatter={(v) => (v > 0 ? nf.format(v) : "")} className="dashboard-trend-label dashboard-trend-label--in" />
                </Bar>
                <Bar dataKey="outQuantity" fill="#dc2626" radius={[6, 6, 0, 0]} maxBarSize={24} minPointSize={3} isAnimationActive animationDuration={550}>
                  <LabelList dataKey="outQuantity" position="top" formatter={(v) => (v > 0 ? nf.format(v) : "")} className="dashboard-trend-label dashboard-trend-label--out" />
                </Bar>
              </BarChart>
            </ResponsiveContainer>
          </div>
        </>
      ) : null}
    </section>
  );
}
