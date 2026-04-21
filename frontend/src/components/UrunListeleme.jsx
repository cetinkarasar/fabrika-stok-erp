import React, { useCallback, useEffect, useMemo, useState } from "react";
import axiosClient from "../api/axiosClient";
import { API_BASE_URL, endpoints } from "../api/endpoints";
import { useToast } from "../context/ToastContext";
import { idToBarkodDisplay, isDusukStok } from "../util/urunDisplay";
import ProductQrModal from "./ProductQrModal";
import ProductQrScannerModal from "./ProductQrScannerModal";
import ScannerErrorBoundary from "./ScannerErrorBoundary";
import StockAdjustmentModal from "./StockAdjustmentModal";
import UrunFormModal from "./UrunFormModal";

const PAGE_SIZE = 8;

function IconSearch() {
  return (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <circle cx="11" cy="11" r="7" />
      <path d="M21 21l-4.3-4.3" />
    </svg>
  );
}

function IconSort({ active, dir }) {
  return (
    <span className={`sort-icon ${active ? "sort-icon--active" : ""}`} aria-hidden>
      <span className={active && dir === "asc" ? "sort-icon__up sort-icon__up--on" : "sort-icon__up"}>▲</span>
      <span className={active && dir === "desc" ? "sort-icon__down sort-icon__down--on" : "sort-icon__down"}>▼</span>
    </span>
  );
}

function IconEdit() {
  return (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M12 20h9M16.5 3.5a2.121 2.121 0 0 1 3 3L7 19l-4 1 1-4L16.5 3.5z" />
    </svg>
  );
}

function IconTrash() {
  return (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="#c62828" strokeWidth="2">
      <path d="M3 6h18M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2m3 0v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6h14zM10 11v6M14 11v6" />
    </svg>
  );
}

function IconCountAdjust() {
  return (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M4 6h16M4 12h10M4 18h7" />
      <path d="M17 10v8M13 14h8" />
    </svg>
  );
}

function IconQr() {
  return (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M3 3h7v7H3zM14 3h7v7h-7zM3 14h7v7H3z" />
      <path d="M14 14h3v3h-3zM19 14h2v2h-2zM17 17h4v4h-4z" />
    </svg>
  );
}

function IconCamera() {
  return (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M23 19a2 2 0 0 1-2 2H3a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h4l2-3h6l2 3h4a2 2 0 0 1 2 2z" />
      <circle cx="12" cy="13" r="4" />
    </svg>
  );
}

function compare(a, b, key, dir) {
  const mul = dir === "asc" ? 1 : -1;
  let va = a[key];
  let vb = b[key];
  if (key === "barkod") {
    va = idToBarkodDisplay(a.id);
    vb = idToBarkodDisplay(b.id);
  }
  if (va == null && vb == null) return 0;
  if (va == null) return 1 * mul;
  if (vb == null) return -1 * mul;
  if (typeof va === "number" && typeof vb === "number") return (va - vb) * mul;
  return String(va).localeCompare(String(vb), "tr") * mul;
}

export default function UrunListeleme() {
  const { showToast } = useToast();
  const [rows, setRows] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [search, setSearch] = useState("");
  const [sort, setSort] = useState({ key: "id", dir: "asc" });
  const [page, setPage] = useState(1);
  const [modal, setModal] = useState({ open: false, mode: "create", row: null });
  const [adjustModal, setAdjustModal] = useState({ open: false, row: null });
  const [qrModal, setQrModal] = useState({ open: false, row: null });
  const [scanModalOpen, setScanModalOpen] = useState(false);

  const load = useCallback(async () => {
    try {
      setLoading(true);
      setError("");
      const { data } = await axiosClient.get(endpoints.urunler);
      setRows(Array.isArray(data) ? data : []);
    } catch (err) {
      setError(err?.response?.data?.message || err?.message || "Ürünler yüklenemedi.");
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  const filtered = useMemo(() => {
    const q = search.trim().toLowerCase();
    if (!q) return rows;
    return rows.filter((r) => {
      const ad = (r.urunAdi || "").toLowerCase();
        const barkod = (r.barkod || idToBarkodDisplay(r.id)).toLowerCase();
      const idStr = String(r.id ?? "");
      return ad.includes(q) || barkod.includes(q) || idStr.includes(q);
    });
  }, [rows, search]);

  const sorted = useMemo(() => {
    const copy = [...filtered];
    copy.sort((a, b) => compare(a, b, sort.key, sort.dir));
    return copy;
  }, [filtered, sort]);

  const totalPages = Math.max(1, Math.ceil(sorted.length / PAGE_SIZE));
  const currentPage = Math.min(page, totalPages);
  const pageRows = useMemo(() => {
    const start = (currentPage - 1) * PAGE_SIZE;
    return sorted.slice(start, start + PAGE_SIZE);
  }, [sorted, currentPage]);

  useEffect(() => {
    setPage(1);
  }, [search, rows.length]);

  useEffect(() => {
    if (page > totalPages) setPage(totalPages);
  }, [page, totalPages]);

  function toggleSort(key) {
    setSort((prev) => {
      if (prev.key !== key) return { key, dir: "asc" };
      return { key, dir: prev.dir === "asc" ? "desc" : "asc" };
    });
  }

  async function handleDelete(row) {
    if (!window.confirm(`“${row.urunAdi}” silinsin mi?`)) return;
    try {
      await axiosClient.delete(endpoints.urun(row.id));
      showToast("Ürün silindi.", "success");
      await load();
    } catch (err) {
      showToast(err?.response?.data?.message || err?.message || "Silinemedi.", "error");
    }
  }

  async function handleFormSubmit(payload) {
    try {
      if (modal.mode === "edit" && modal.row) {
        await axiosClient.put(endpoints.urun(modal.row.id), payload);
        showToast("Ürün güncellendi.", "success");
      } else {
        await axiosClient.post(endpoints.urunler, payload);
        showToast("Ürün eklendi.", "success");
      }
      setModal({ open: false, mode: "create", row: null });
      await load();
    } catch (err) {
      showToast(err?.response?.data?.message || err?.message || "Kayıt başarısız.", "error");
    }
  }

  async function handleStockAdjustmentSubmit({ productId, actualQuantity, reason }) {
    try {
      await axiosClient.post(endpoints.stockMovementAdjustment, {
        productId,
        actualQuantity,
        reason,
      });
      showToast("Sayim duzeltmesi kaydedildi.", "success");
      setAdjustModal({ open: false, row: null });
      await load();
    } catch (err) {
      showToast(err?.response?.data?.message || err?.message || "Sayim duzeltmesi kaydedilemedi.", "error");
    }
  }

  function handleQrScanned(rawValue) {
    const value = String(rawValue || "").trim();
    if (!value) {
      showToast("QR icerigi okunamadi.", "error");
      return;
    }
    setSearch(value);
    setScanModalOpen(false);
    showToast("QR okundu. Urun listesi filtrelendi.", "success");
  }

  const pageNumbers = useMemo(() => {
    const n = totalPages;
    if (n <= 7) return Array.from({ length: n }, (_, i) => i + 1);
    const cur = currentPage;
    const set = new Set([1, n, cur, cur - 1, cur + 1]);
    const arr = [...set].filter((x) => x >= 1 && x <= n).sort((a, b) => a - b);
    const out = [];
    for (let i = 0; i < arr.length; i++) {
      if (i > 0 && arr[i] - arr[i - 1] > 1) out.push("…");
      out.push(arr[i]);
    }
    return out;
  }, [totalPages, currentPage]);

  return (
    <div className="urun-page">
      <div className="urun-page__head">
        <h1 className="urun-page__title">Ürün Listeleme</h1>
        <button type="button" className="btn btn--success" onClick={() => setModal({ open: true, mode: "create", row: null })}>
          + Yeni Ürün Ekle
        </button>
      </div>

      <p className="urun-page__api-hint" style={{ margin: "0 0 14px" }}>
        <strong>Mevcut stok</strong> depo dışı (serbest) miktardır. Depoya taşıma veya depolu giriş hareketi bu sütunu azaltır; depodaki adet depo listesi / depo-ürün stoklarında görünür.
      </p>

      <section className="card card--search">
        <div className="card__label">Search</div>
        <div className="search-row">
          <div className="search-field">
            <span className="search-field__icon">
              <IconSearch />
            </span>
            <input
              type="search"
              className="search-field__input"
              placeholder="Barkod veya Ürün Adı ile Ara..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              aria-label="Barkod veya ürün adı ile ara"
            />
          </div>
          <button type="button" className="btn btn--primary search-scan-btn" onClick={() => setScanModalOpen(true)}>
            <IconCamera />
            Barkod Tara
          </button>
        </div>
      </section>

      <p className="urun-page__api-hint" title="API tabanı">
        Veri kaynağı: {API_BASE_URL}
        {endpoints.urunler}
      </p>

      {loading && <div className="state state--loading">Yükleniyor…</div>}
      {!loading && error && <div className="state state--error">{error}</div>}

      {!loading && !error && (
        <section className="card card--table">
          <div className="table-scroll">
            <table className="data-table data-table--zebra">
              <thead>
                <tr>
                  {[
                    { key: "id", label: "ID" },
                    { key: "barkod", label: "Barkod" },
                    { key: "urunAdi", label: "Ürün Adı" },
                    { key: "kategori", label: "Kategori" },
                    { key: "birim", label: "Birim" },
                    { key: "mevcutStok", label: "Mevcut Stok" },
                    { key: "minimumStok", label: "Kritik Seviye" },
                  ].map((col) => (
                    <th key={col.key}>
                      <button type="button" className="th-btn" onClick={() => toggleSort(col.key)}>
                        {col.label}
                        <IconSort active={sort.key === col.key} dir={sort.dir} />
                      </button>
                    </th>
                  ))}
                  <th className="data-table__actions">Aksiyonlar</th>
                </tr>
              </thead>
              <tbody>
                {pageRows.length === 0 ? (
                  <tr>
                    <td colSpan={8} className="data-table__empty">
                      Kayıt bulunamadı.
                    </td>
                  </tr>
                ) : (
                  pageRows.map((row) => (
                    <tr key={row.id}>
                      <td>{row.id}</td>
                      <td className="mono">{idToBarkodDisplay(row.id)}</td>
                      <td>{row.urunAdi ?? "—"}</td>
                      <td>{row.kategori ?? "—"}</td>
                      <td>{row.birim ?? "—"}</td>
                      <td>
                        <span className={isDusukStok(row) ? "stock-low" : ""}>{row.mevcutStok ?? "—"}</span>
                      </td>
                      <td>{row.minimumStok ?? "—"}</td>
                      <td>
                        <div className="row-actions row-actions--labeled">
                          <button
                            type="button"
                            className="icon-btn icon-btn--edit"
                            title="Düzenle"
                            onClick={() => setModal({ open: true, mode: "edit", row })}
                          >
                            <IconEdit />
                            <span className="icon-btn__label">Düzenle</span>
                          </button>
                          <button type="button" className="icon-btn icon-btn--danger" title="Sil" onClick={() => handleDelete(row)}>
                            <IconTrash />
                            <span className="icon-btn__label">Sil</span>
                          </button>
                          <button
                            type="button"
                            className="icon-btn icon-btn--edit"
                            title="Sayim yap"
                            onClick={() => setAdjustModal({ open: true, row })}
                          >
                            <IconCountAdjust />
                            <span className="icon-btn__label">Sayim Yap</span>
                          </button>
                          <button
                            type="button"
                            className="icon-btn icon-btn--edit"
                            title="QR Kod"
                            onClick={() => setQrModal({ open: true, row })}
                          >
                            <IconQr />
                            <span className="icon-btn__label">QR Kod</span>
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>

          <div className="pagination">
            <span className="pagination__label">Sayfa:</span>
            <button type="button" className="page-nav" disabled={currentPage <= 1} onClick={() => setPage((p) => Math.max(1, p - 1))} aria-label="Önceki sayfa">
              ‹
            </button>
            {pageNumbers.map((p, i) =>
              p === "…" ? (
                <span key={`e-${i}`} className="page-ellipsis">
                  …
                </span>
              ) : (
                <button
                  key={p}
                  type="button"
                  className={`page-num ${p === currentPage ? "page-num--active" : ""}`}
                  onClick={() => setPage(p)}
                >
                  {p}
                </button>
              )
            )}
            <button
              type="button"
              className="page-nav"
              disabled={currentPage >= totalPages}
              onClick={() => setPage((p) => Math.min(totalPages, p + 1))}
              aria-label="Sonraki sayfa"
            >
              ›
            </button>
          </div>
        </section>
      )}

      <UrunFormModal
        open={modal.open}
        mode={modal.mode}
        initial={modal.row}
        onClose={() => setModal({ open: false, mode: "create", row: null })}
        onSubmit={handleFormSubmit}
      />
      <StockAdjustmentModal
        open={adjustModal.open}
        row={adjustModal.row}
        onClose={() => setAdjustModal({ open: false, row: null })}
        onSubmit={handleStockAdjustmentSubmit}
      />
      <ProductQrModal
        open={qrModal.open}
        row={qrModal.row}
        onClose={() => setQrModal({ open: false, row: null })}
      />
      <ScannerErrorBoundary onClose={() => setScanModalOpen(false)}>
        <ProductQrScannerModal
          open={scanModalOpen}
          onClose={() => setScanModalOpen(false)}
          onScan={handleQrScanned}
        />
      </ScannerErrorBoundary>
    </div>
  );
}
