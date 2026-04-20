import React, { useCallback, useEffect, useMemo, useRef, useState } from "react";
import { Link } from "react-router-dom";
import axiosClient from "../api/axiosClient";
import { endpoints } from "../api/endpoints";
import { buildMovementParams, fetchMastersForStockPage, fetchStockMovementsForUi } from "../api/stockMovementsClient";
import { useToast } from "../context/ToastContext";

const PAGE_SIZE = 10;
const nf = new Intl.NumberFormat("tr-TR");

function apiMessage(err, fallback) {
  const d = err?.response?.data;
  if (typeof d === "string") return d;
  return d?.message || err?.message || fallback;
}

function formatDateTime(iso) {
  if (!iso) return "—";
  try {
    return new Date(iso).toLocaleString("tr-TR", {
      dateStyle: "short",
      timeStyle: "short",
    });
  } catch {
    return String(iso);
  }
}

function productLabel(p) {
  if (!p) return "";
  const bc = p.barcode ? String(p.barcode) : "";
  return bc ? `${p.name} (${bc})` : p.name || `Ürün #${p.id}`;
}

function productLabelWithStock(p, showStock) {
  const base = productLabel(p);
  if (!showStock || !p) return base;
  return `${base} — genel stok: ${nf.format(p.currentStock ?? 0)}`;
}

function formatWarehouseLabel(w) {
  if (!w) return "";
  const base = w.name ?? "";
  const ana = w.anaDepo ? " (Ana depo)" : "";
  const dol = Number(w.mevcutDoluluk ?? 0);
  const kap = w.kapasite != null ? Number(w.kapasite) : null;
  if (kap != null && kap > 0) {
    return `${base}${ana} — doluluk ${nf.format(dol)}/${nf.format(kap)}`;
  }
  return `${base}${ana} — doluluk: ${nf.format(dol)}`;
}

function sameId(a, b) {
  if (a == null || b == null) return false;
  return Number(a) === Number(b);
}

function renderQuantityCell(row) {
  if (row.movementType === "ADJUSTMENT") {
    const oldQty = row.adjustmentOldQuantity;
    const newQty = row.adjustmentNewQuantity ?? row.quantity;
    if (oldQty != null || newQty != null) {
      return (
        <div className="stok-qty-change">
          <span className="stok-qty-change__old">Eski: {oldQty != null ? nf.format(oldQty) : "—"}</span>
          <span className="stok-qty-change__new">Güncel: {newQty != null ? nf.format(newQty) : "—"}</span>
        </div>
      );
    }
  }
  return row.quantity ?? "—";
}

function SearchableProductField({ products, valueId, onChange, disabled, placeholder, showStock }) {
  const [open, setOpen] = useState(false);
  const [text, setText] = useState("");
  const rootRef = useRef(null);
  const stockOn = Boolean(showStock);

  const selected = useMemo(() => products.find((p) => sameId(p.id, valueId)) || null, [products, valueId]);

  useEffect(() => {
    if (valueId != null) {
      const p = products.find((x) => sameId(x.id, valueId));
      if (p) setText(productLabelWithStock(p, stockOn));
    }
  }, [valueId, products, stockOn]);

  const filtered = useMemo(() => {
    const q = text.trim().toLowerCase();
    if (!q) return products.slice(0, 80);
    return products
      .filter((p) => {
        const n = (p.name || "").toLowerCase();
        const b = (p.barcode || "").toLowerCase();
        const id = String(p.id ?? "");
        return n.includes(q) || b.includes(q) || id.includes(q);
      })
      .slice(0, 80);
  }, [products, text]);

  useEffect(() => {
    function onDoc(e) {
      if (!rootRef.current?.contains(e.target)) setOpen(false);
    }
    document.addEventListener("mousedown", onDoc);
    return () => document.removeEventListener("mousedown", onDoc);
  }, []);

  function pick(p) {
    onChange(p.id);
    setText(productLabelWithStock(p, stockOn));
    setOpen(false);
  }

  function clear() {
    onChange(null);
    setText("");
    setOpen(false);
  }

  return (
    <div className="search-dd" ref={rootRef}>
      <input
        className="search-dd__input"
        type="text"
        autoComplete="off"
        disabled={disabled}
        placeholder={placeholder || "Ürün ara (ad, barkod, id)…"}
        value={text}
        onChange={(e) => {
          setText(e.target.value);
          setOpen(true);
          onChange(null);
        }}
        onFocus={() => setOpen(true)}
      />
      {open && !disabled && (
        <ul className="search-dd__list" role="listbox">
          <li>
            <button type="button" className="search-dd__opt search-dd__opt--muted" onClick={clear}>
              (Tümü / temizle)
            </button>
          </li>
          {filtered.map((p) => (
            <li key={p.id}>
              <button type="button" className="search-dd__opt" onClick={() => pick(p)}>
                <span className="search-dd__name">{p.name}</span>
                <span className="search-dd__meta">
                  {stockOn && <span className="search-dd__stock">Genel stok: {nf.format(p.currentStock ?? 0)} · </span>}
                  {p.barcode || `#${p.id}`}
                </span>
              </button>
            </li>
          ))}
          {filtered.length === 0 && <li className="search-dd__empty">Sonuç yok</li>}
        </ul>
      )}
    </div>
  );
}

export default function StokHareketleri() {
  const { showToast } = useToast();
  const [rows, setRows] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [page, setPage] = useState(1);

  const [startDate, setStartDate] = useState("");
  const [endDate, setEndDate] = useState("");
  const [movementType, setMovementType] = useState("");
  const [warehouseId, setWarehouseId] = useState("");
  const [productId, setProductId] = useState(null);
  const [createdByUsername, setCreatedByUsername] = useState("");
  const [productFilterKey, setProductFilterKey] = useState(0);

  const [products, setProducts] = useState([]);
  const [warehouses, setWarehouses] = useState([]);
  const [personnel, setPersonnel] = useState([]);

  const [mwWarehouseId, setMwWarehouseId] = useState("");
  const [mwMovementType, setMwMovementType] = useState("IN");
  const [mwProductId, setMwProductId] = useState(null);
  const [mwProductKey, setMwProductKey] = useState(0);
  const [mwQty, setMwQty] = useState("");
  const [mwDesc, setMwDesc] = useState("");
  const [mwPersonnelId, setMwPersonnelId] = useState("");
  const [submittingManual, setSubmittingManual] = useState(false);
  const [mwDepoUrunMiktari, setMwDepoUrunMiktari] = useState(null);

  useEffect(() => {
    if (mwMovementType !== "OUT" || mwWarehouseId === "" || mwProductId == null) {
      setMwDepoUrunMiktari(null);
      return;
    }
    let cancelled = false;
    (async () => {
      try {
        const { data } = await axiosClient.get(endpoints.depoUrunStoku(Number(mwWarehouseId), mwProductId));
        if (!cancelled) setMwDepoUrunMiktari(data?.miktar != null ? Number(data.miktar) : 0);
      } catch {
        if (!cancelled) setMwDepoUrunMiktari(0);
      }
    })();
    return () => {
      cancelled = true;
    };
  }, [mwMovementType, mwWarehouseId, mwProductId]);

  const secilenMwDepo = useMemo(() => warehouses.find((w) => sameId(w.id, mwWarehouseId)) || null, [warehouses, mwWarehouseId]);
  const secilenMwUrun = useMemo(() => products.find((p) => sameId(p.id, mwProductId)) || null, [products, mwProductId]);

  const refresh = useCallback(async () => {
    try {
      setLoading(true);
      setError("");
      const masters = await fetchMastersForStockPage(axiosClient);
      setProducts(masters.products);
      setWarehouses(masters.warehouses);
      setPersonnel(masters.personnel || []);
      const filter = { startDate, endDate, movementType, warehouseId, productId, createdByUsername };
      const data = await fetchStockMovementsForUi(axiosClient, filter, masters);
      setRows(data);
      setPage(1);
    } catch (err) {
      setRows([]);
      const msg = apiMessage(err, "Stok hareketleri yüklenemedi.");
      setError(msg);
      showToast(msg, "error");
    } finally {
      setLoading(false);
    }
  }, [startDate, endDate, movementType, warehouseId, productId, createdByUsername, showToast]);

  useEffect(() => {
    refresh();
  }, [refresh]);

  const totalPages = Math.max(1, Math.ceil(rows.length / PAGE_SIZE));
  const pageRows = useMemo(() => {
    const p = Math.min(page, totalPages);
    const start = (p - 1) * PAGE_SIZE;
    return rows.slice(start, start + PAGE_SIZE);
  }, [rows, page, totalPages]);

  useEffect(() => {
    if (page > totalPages) setPage(totalPages);
  }, [page, totalPages]);

  function resetFilters() {
    setStartDate("");
    setEndDate("");
    setMovementType("");
    setWarehouseId("");
    setProductId(null);
    setCreatedByUsername("");
    setProductFilterKey((k) => k + 1);
  }

  async function downloadReport(type) {
    try {
      const params = buildMovementParams({ startDate, endDate, movementType, warehouseId, productId, createdByUsername });
      const url = type === "excel" ? endpoints.reportsExcel : endpoints.reportsPdf;
      const ext = type === "excel" ? "xlsx" : "pdf";
      const { data } = await axiosClient.get(url, { params, responseType: "blob" });
      const blobUrl = window.URL.createObjectURL(new Blob([data]));
      const link = document.createElement("a");
      link.href = blobUrl;
      link.download = `stok_raporu_${new Date().toISOString().slice(0, 10)}.${ext}`;
      document.body.appendChild(link);
      link.click();
      link.remove();
      window.URL.revokeObjectURL(blobUrl);
      showToast(`${type.toUpperCase()} raporu indirildi.`, "success");
    } catch (err) {
      showToast(apiMessage(err, "Rapor indirilemedi."), "error");
    }
  }

  function resetManualForm() {
    setMwWarehouseId("");
    setMwMovementType("IN");
    setMwProductId(null);
    setMwProductKey((k) => k + 1);
    setMwQty("");
    setMwDesc("");
    setMwPersonnelId("");
  }

  async function handleManualMovement(e) {
    e.preventDefault();
    const wid = mwWarehouseId === "" ? null : Number(mwWarehouseId);
    const qty = mwQty === "" ? NaN : Number(mwQty);
    if (!wid) {
      showToast("Depo seçin.", "error");
      return;
    }
    if (mwProductId == null) {
      showToast("Ürün seçin.", "error");
      return;
    }
    if (!Number.isFinite(qty) || qty <= 0) {
      showToast("Miktar sıfırdan büyük olmalıdır.", "error");
      return;
    }
    const w = warehouses.find((x) => sameId(x.id, wid));
    if (w && mwMovementType === "IN") {
      const kap = w.kapasite != null ? Number(w.kapasite) : null;
      const dol = Number(w.mevcutDoluluk ?? 0);
      if (kap != null && kap > 0 && dol + qty > kap) {
        showToast(`Depo dolu veya kapasite yetersiz. Doluluk: ${nf.format(dol)}/${nf.format(kap)}.`, "error");
        return;
      }
    }
    const pu = products.find((x) => sameId(x.id, mwProductId));
    if (pu && mwMovementType === "IN") {
      const gen = Number(pu.currentStock ?? 0);
      if (qty > gen) {
        showToast(`Genel stok yetersiz. Mevcut: ${nf.format(gen)}.`, "error");
        return;
      }
    }
    if (mwMovementType === "OUT") {
      const dep = mwDepoUrunMiktari != null ? mwDepoUrunMiktari : 0;
      if (qty > dep) {
        showToast(`Depoda yeterli ürün yok. Bu depoda: ${nf.format(dep)}.`, "error");
        return;
      }
    }
    const body = {
      warehouseId: wid,
      productId: mwProductId,
      movementType: mwMovementType,
      quantity: qty,
      description: mwDesc.trim() || null,
    };
    if (mwPersonnelId !== "") {
      body.personnelId = Number(mwPersonnelId);
    }
    try {
      setSubmittingManual(true);
      try {
        await axiosClient.post(endpoints.stockMovements, body);
      } catch (err) {
        if (err?.response?.status !== 404) throw err;
        const legacy = {
          depoId: wid,
          urunId: mwProductId,
          miktar: qty,
          hareketTipi: mwMovementType,
          aciklama: body.description,
          personelId: body.personnelId ?? null,
          tedarikId: null,
          tarih: new Date().toISOString(),
        };
        await axiosClient.post(endpoints.stokhareketleri, legacy);
      }
      showToast("Depo hareketi kaydedildi.", "success");
      resetManualForm();
      await refresh();
    } catch (err) {
      showToast(apiMessage(err, "Kayıt oluşturulamadı."), "error");
    } finally {
      setSubmittingManual(false);
    }
  }

  return (
    <div className="urun-page">
      <div className="urun-page__head">
        <div>
          <h1 className="urun-page__title">Stok hareketleri</h1>
          <p className="urun-page__subtitle">
            Depo sorumlusu aşağıdaki formdan <strong>seçtiği depo</strong> için ürün <strong>giriş</strong> veya <strong>çıkış</strong> kaydı oluşturur; kayıt hem listeye düşer hem depo stok miktarını günceller. Ana / yan depo ayrımını{" "}
            <Link to="/depolar">Depo yönetimi</Link> üzerinden tanımlayın. Tedarik kaynaklı girişler ayrıca burada listelenir.
          </p>
        </div>
      </div>

      <section className="card stok-manual-card">
        <h2 className="stok-manual-card__title">Manuel depo giriş / çıkış</h2>
        <form className="stok-manual-form" onSubmit={handleManualMovement}>
          <div className="stok-manual-form__grid">
            <label className="field">
              <span>Depo</span>
              <select value={mwWarehouseId} onChange={(e) => setMwWarehouseId(e.target.value)} required disabled={submittingManual}>
                <option value="">Depo seçin</option>
                {warehouses.map((w) => (
                  <option key={w.id} value={w.id}>
                    {formatWarehouseLabel(w)}
                  </option>
                ))}
              </select>
            </label>
            <label className="field">
              <span>Hareket</span>
              <select value={mwMovementType} onChange={(e) => setMwMovementType(e.target.value)} disabled={submittingManual}>
                <option value="IN">Giriş (depoya)</option>
                <option value="OUT">Çıkış (depodan)</option>
              </select>
            </label>
            <label className="field field--span2">
              <span>Ürün</span>
              <SearchableProductField
                key={mwProductKey}
                products={products}
                valueId={mwProductId}
                onChange={setMwProductId}
                disabled={submittingManual}
                placeholder="Ürün ara…"
                showStock
              />
            </label>
            <label className="field">
              <span>Miktar</span>
              <input type="number" min={1} value={mwQty} onChange={(e) => setMwQty(e.target.value)} required disabled={submittingManual} />
            </label>
            <label className="field">
              <span>İşlemi yapan (isteğe bağlı)</span>
              <select value={mwPersonnelId} onChange={(e) => setMwPersonnelId(e.target.value)} disabled={submittingManual}>
                <option value="">—</option>
                {personnel.map((p) => (
                  <option key={p.id} value={p.id}>
                    {p.adSoyad ?? `ID ${p.id}`}
                  </option>
                ))}
              </select>
            </label>
            <label className="field field--span2">
              <span>Açıklama (isteğe bağlı)</span>
              <input type="text" value={mwDesc} onChange={(e) => setMwDesc(e.target.value)} maxLength={500} disabled={submittingManual} placeholder="Örn. Sevkiyat, sayım düzeltmesi…" />
            </label>
          </div>
          {(secilenMwDepo || secilenMwUrun) && (
            <div className="stok-manual-hints" aria-live="polite">
              {secilenMwDepo && (
                <p className="stok-manual-hints__line">
                  <strong>Seçili depo:</strong> {formatWarehouseLabel(secilenMwDepo)}
                  {secilenMwDepo.kapasite != null &&
                    secilenMwDepo.kapasite > 0 &&
                    ` · Boş yer: ${nf.format(Math.max(0, secilenMwDepo.kapasite - Number(secilenMwDepo.mevcutDoluluk ?? 0)))}`}
                </p>
              )}
              {secilenMwUrun && (
                <p className="stok-manual-hints__line">
                  <strong>Seçili ürün genel stok:</strong> {nf.format(secilenMwUrun.currentStock ?? 0)}
                  {mwMovementType === "OUT" && mwDepoUrunMiktari != null && (
                    <span>
                      {" "}
                      · <strong>Bu depodaki miktar:</strong> {nf.format(mwDepoUrunMiktari)}
                    </span>
                  )}
                </p>
              )}
            </div>
          )}
          <div className="stok-manual-form__actions">
            <button type="button" className="btn btn--ghost" onClick={resetManualForm} disabled={submittingManual}>
              Formu temizle
            </button>
            <button type="submit" className="btn btn--primary" disabled={submittingManual || loading}>
              {submittingManual ? "Kaydediliyor…" : "Kaydet"}
            </button>
          </div>
        </form>
      </section>

      <div className="stok-filters card">
        <div className="stok-filters__grid">
          <label className="field">
            <span>Başlangıç tarihi</span>
            <input type="date" value={startDate} onChange={(e) => setStartDate(e.target.value)} />
          </label>
          <label className="field">
            <span>Bitiş tarihi</span>
            <input type="date" value={endDate} onChange={(e) => setEndDate(e.target.value)} />
          </label>
          <label className="field">
            <span>Hareket tipi</span>
            <select value={movementType} onChange={(e) => setMovementType(e.target.value)}>
              <option value="">Tümü</option>
              <option value="IN">Giriş (IN)</option>
              <option value="OUT">Çıkış (OUT)</option>
              <option value="ADJUSTMENT">Sayım Düzeltme</option>
              <option value="TRANSFER">Transfer</option>
              <option value="DUZELTME">Düzeltme</option>
            </select>
          </label>
          <label className="field">
            <span>Depo</span>
            <select value={warehouseId} onChange={(e) => setWarehouseId(e.target.value)}>
              <option value="">Tüm depolar</option>
              {warehouses.map((w) => (
                <option key={w.id} value={w.id}>
                  {formatWarehouseLabel(w)}
                </option>
              ))}
            </select>
          </label>
          <label className="field field--span2">
            <span>Ürün</span>
            <SearchableProductField
              key={productFilterKey}
              products={products}
              valueId={productId}
              onChange={setProductId}
              disabled={loading}
              placeholder="Filtre için ürün ara…"
              showStock
            />
          </label>
          <label className="field">
            <span>İşlemi yapan kullanıcı</span>
            <input
              type="text"
              value={createdByUsername}
              onChange={(e) => setCreatedByUsername(e.target.value)}
              placeholder="or. admin"
            />
          </label>
        </div>
        <div className="stok-filters__actions">
          <button type="button" className="btn btn--ghost" onClick={resetFilters}>
            Filtreleri temizle
          </button>
          <button type="button" className="btn btn--ghost" onClick={() => refresh()} disabled={loading}>
            Yenile
          </button>
        </div>
      </div>

      {error && !loading && (
        <div className="state state--error" style={{ marginBottom: 16 }}>
          {error}
        </div>
      )}

      <div className="card card--table">
        <div className="stok-report-actions">
          <button type="button" className="btn btn--ghost btn--mini" onClick={() => downloadReport("excel")} title="Excel indir">
            XLSX
          </button>
          <button type="button" className="btn btn--ghost btn--mini" onClick={() => downloadReport("pdf")} title="PDF indir">
            PDF
          </button>
        </div>
        {loading ? (
          <div className="state">Yükleniyor…</div>
        ) : (
          <div className="table-scroll">
            <table className="data-table data-table--stok">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Tarih / saat</th>
                  <th>Ürün</th>
                  <th>Tip</th>
                  <th>Miktar</th>
                  <th>Kaynak depo</th>
                  <th>Hedef depo</th>
                  <th>Oluşturan</th>
                  <th>Açıklama</th>
                </tr>
              </thead>
              <tbody>
                {pageRows.length === 0 ? (
                  <tr>
                    <td colSpan={9} className="data-table__empty">
                      Kayıt bulunamadı.
                    </td>
                  </tr>
                ) : (
                  pageRows.map((r) => (
                    <tr key={r.id}>
                      <td>{r.id}</td>
                      <td>{formatDateTime(r.movementAt)}</td>
                      <td>
                        <div className="stok-prod">
                          <span className="stok-prod__bc">{r.productBarcode || "—"}</span>
                          <span className="stok-prod__nm">{r.productName || "—"}</span>
                        </div>
                      </td>
                      <td>
                        <span
                          className={`mv-badge mv-badge--${
                            r.movementType === "OUT" ? "out" : r.movementType === "ADJUSTMENT" ? "adj" : "in"
                          }`}
                        >
                          {r.movementType === "OUT"
                            ? "ÇIKIŞ"
                            : r.movementType === "ADJUSTMENT"
                              ? "SAYIM DÜZELTME"
                              : "GİRİŞ"}
                        </span>
                      </td>
                      <td>{renderQuantityCell(r)}</td>
                      <td>{r.sourceWarehouseName || "—"}</td>
                      <td>{r.targetWarehouseName || "—"}</td>
                      <td>{r.createdByPersonnelName || "—"}</td>
                      <td className="data-table__note">{r.description || "—"}</td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        )}
        {!loading && rows.length > PAGE_SIZE && (
          <div className="pagination">
            <span className="pagination__label">
              {rows.length} kayıt · sayfa {Math.min(page, totalPages)} / {totalPages}
            </span>
            <button type="button" className="page-nav" disabled={page <= 1} onClick={() => setPage((p) => p - 1)}>
              ‹
            </button>
            <button
              type="button"
              className="page-nav"
              disabled={page >= totalPages}
              onClick={() => setPage((p) => p + 1)}
            >
              ›
            </button>
          </div>
        )}
      </div>
    </div>
  );
}
