import React, { useEffect, useMemo, useRef, useState } from "react";
import axiosClient from "../api/axiosClient";
import { endpoints } from "../api/endpoints";
import { fetchMastersForStockPage } from "../api/stockMovementsClient";
import { useToast } from "../context/ToastContext";

const nf = new Intl.NumberFormat("tr-TR");

function apiMessage(err, fallback) {
  const d = err?.response?.data;
  if (typeof d === "string") return d;
  return d?.message || err?.message || fallback;
}

function sameId(a, b) {
  if (a == null || b == null) return false;
  return Number(a) === Number(b);
}

function productLabel(p) {
  if (!p) return "";
  return p.barcode ? `${p.name} (${p.barcode})` : p.name || `Ürün #${p.id}`;
}

function SearchableProductField({ products, valueId, onChange, disabled }) {
  const [open, setOpen] = useState(false);
  const [text, setText] = useState("");
  const rootRef = useRef(null);

  const selected = useMemo(() => products.find((p) => sameId(p.id, valueId)) || null, [products, valueId]);

  useEffect(() => {
    if (selected) {
      setText(productLabel(selected));
    }
  }, [selected]);

  const filtered = useMemo(() => {
    const q = text.trim().toLowerCase();
    if (!q) return products.slice(0, 80);
    return products
      .filter((p) => {
        const n = String(p.name || "").toLowerCase();
        const b = String(p.barcode || "").toLowerCase();
        const id = String(p.id || "");
        return n.includes(q) || b.includes(q) || id.includes(q);
      })
      .slice(0, 80);
  }, [products, text]);

  useEffect(() => {
    function onDocClick(e) {
      if (!rootRef.current?.contains(e.target)) setOpen(false);
    }
    document.addEventListener("mousedown", onDocClick);
    return () => document.removeEventListener("mousedown", onDocClick);
  }, []);

  function pick(product) {
    setText(productLabel(product));
    onChange(product.id);
    setOpen(false);
  }

  return (
    <div className="search-dd" ref={rootRef}>
      <input
        className="search-dd__input"
        type="text"
        autoComplete="off"
        disabled={disabled}
        placeholder="Ürün ara (ad, barkod, id)…"
        value={text}
        onFocus={() => setOpen(true)}
        onChange={(e) => {
          setText(e.target.value);
          onChange(null);
          setOpen(true);
        }}
      />
      {open && !disabled && (
        <ul className="search-dd__list" role="listbox">
          {filtered.map((p) => (
            <li key={p.id}>
              <button type="button" className="search-dd__opt" onClick={() => pick(p)}>
                <span className="search-dd__name">{p.name}</span>
                <span className="search-dd__meta">
                  Genel stok: {nf.format(p.currentStock ?? 0)} · {p.barcode || `#${p.id}`}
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

function formatWarehouseLabel(w) {
  if (!w) return "";
  const cap = w.kapasite != null ? Number(w.kapasite) : null;
  const fill = Number(w.mevcutDoluluk ?? 0);
  if (cap != null && cap > 0) {
    return `${w.name} - doluluk ${nf.format(fill)}/${nf.format(cap)}`;
  }
  return `${w.name} - doluluk ${nf.format(fill)}`;
}

export default function WarehouseTransferPage() {
  const { showToast } = useToast();
  const [products, setProducts] = useState([]);
  const [warehouses, setWarehouses] = useState([]);
  const [loadingMasters, setLoadingMasters] = useState(true);
  const [submitting, setSubmitting] = useState(false);

  const [productId, setProductId] = useState(null);
  const [sourceWarehouseId, setSourceWarehouseId] = useState("");
  const [targetWarehouseId, setTargetWarehouseId] = useState("");
  const [quantity, setQuantity] = useState("");
  const [description, setDescription] = useState("");
  const [sourceWarehouseStock, setSourceWarehouseStock] = useState(null);

  useEffect(() => {
    let cancelled = false;
    async function load() {
      try {
        setLoadingMasters(true);
        const masters = await fetchMastersForStockPage(axiosClient);
        if (cancelled) return;
        setProducts(masters.products || []);
        setWarehouses(masters.warehouses || []);
      } catch (err) {
        if (!cancelled) {
          showToast(apiMessage(err, "Transfer için gerekli veriler yüklenemedi."), "error");
        }
      } finally {
        if (!cancelled) setLoadingMasters(false);
      }
    }
    load();
    return () => {
      cancelled = true;
    };
  }, [showToast]);

  const selectedProduct = useMemo(() => products.find((p) => sameId(p.id, productId)) || null, [products, productId]);
  const sameWarehouseSelected =
    sourceWarehouseId !== "" && targetWarehouseId !== "" && Number(sourceWarehouseId) === Number(targetWarehouseId);

  useEffect(() => {
    if (sourceWarehouseId === "" || productId == null) {
      setSourceWarehouseStock(null);
      return;
    }
    let cancelled = false;
    (async () => {
      try {
        const { data } = await axiosClient.get(endpoints.depoUrunStoku(Number(sourceWarehouseId), Number(productId)));
        if (!cancelled) {
          setSourceWarehouseStock(data?.miktar != null ? Number(data.miktar) : 0);
        }
      } catch {
        if (!cancelled) setSourceWarehouseStock(null);
      }
    })();
    return () => {
      cancelled = true;
    };
  }, [sourceWarehouseId, productId]);

  function resetForm() {
    setProductId(null);
    setSourceWarehouseId("");
    setTargetWarehouseId("");
    setQuantity("");
    setDescription("");
  }

  async function handleSubmit(e) {
    e.preventDefault();
    const qty = Number(quantity);
    if (productId == null) {
      showToast("Ürün seçin.", "error");
      return;
    }
    if (sourceWarehouseId === "" || targetWarehouseId === "") {
      showToast("Kaynak ve hedef depo seçilmelidir.", "error");
      return;
    }
    if (sameWarehouseSelected) {
      showToast("Kaynak ve hedef depo aynı olamaz.", "error");
      return;
    }
    if (!Number.isFinite(qty) || qty <= 0) {
      showToast("Miktar sıfırdan büyük olmalıdır.", "error");
      return;
    }
    if (sourceWarehouseStock != null && qty > sourceWarehouseStock) {
      showToast(`Kaynak depoda yeterli stok yok. Mevcut: ${nf.format(sourceWarehouseStock)}, istenen: ${nf.format(qty)}.`, "error");
      return;
    }

    const body = {
      productId: Number(productId),
      sourceWarehouseId: Number(sourceWarehouseId),
      targetWarehouseId: Number(targetWarehouseId),
      quantity: qty,
      description: description.trim() || null,
    };

    try {
      setSubmitting(true);
      await axiosClient.post(endpoints.warehouseTransfers, body);
      showToast("Transfer başarıyla tamamlandı.", "success");
      resetForm();
    } catch (err) {
      const rawMessage = apiMessage(err, "Transfer işlemi başarısız oldu.");
      const msg = /insufficient stock/i.test(rawMessage)
        ? "Kaynak depoda yeterli stok yok."
        : rawMessage;
      showToast(msg, "error");
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="urun-page">
      <div className="urun-page__head">
        <div>
          <h1 className="urun-page__title">Depolar Arası Transfer</h1>
          <p className="urun-page__subtitle">
            Bu ekran ürünleri depolar arasında güvenli şekilde taşır. Her işlem tek transaction içinde hem çıkış hem giriş hareketi
            olarak kaydedilir.
          </p>
        </div>
      </div>

      <section className="card stok-manual-card">
        <h2 className="stok-manual-card__title">Transfer Formu</h2>
        <form className="stok-manual-form" onSubmit={handleSubmit}>
          <div className="stok-manual-form__grid">
            <label className="field field--span2">
              <span>Ürün</span>
              <SearchableProductField products={products} valueId={productId} onChange={setProductId} disabled={submitting || loadingMasters} />
            </label>

            <label className="field">
              <span>Kaynak Depo</span>
              <select
                value={sourceWarehouseId}
                onChange={(e) => setSourceWarehouseId(e.target.value)}
                required
                disabled={submitting || loadingMasters}
              >
                <option value="">Depo seçin</option>
                {warehouses.map((w) => (
                  <option key={w.id} value={w.id}>
                    {formatWarehouseLabel(w)}
                  </option>
                ))}
              </select>
            </label>

            <label className="field">
              <span>Hedef Depo</span>
              <select
                value={targetWarehouseId}
                onChange={(e) => setTargetWarehouseId(e.target.value)}
                required
                disabled={submitting || loadingMasters}
              >
                <option value="">Depo seçin</option>
                {warehouses.map((w) => (
                  <option key={w.id} value={w.id} disabled={sourceWarehouseId !== "" && Number(sourceWarehouseId) === Number(w.id)}>
                    {formatWarehouseLabel(w)}
                  </option>
                ))}
              </select>
            </label>

            <label className="field">
              <span>Miktar</span>
              <input
                type="number"
                min={1}
                step={1}
                value={quantity}
                onChange={(e) => setQuantity(e.target.value)}
                required
                disabled={submitting || loadingMasters}
              />
            </label>

            <label className="field field--span2">
              <span>Açıklama (isteğe bağlı)</span>
              <input
                type="text"
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                maxLength={500}
                disabled={submitting || loadingMasters}
                placeholder="Örn. Sevkiyat hazırlığı için transfer"
              />
            </label>
          </div>

          {(selectedProduct || sameWarehouseSelected) && (
            <div className="stok-manual-hints" aria-live="polite">
              {selectedProduct && (
                <p className="stok-manual-hints__line">
                  <strong>Seçili ürün genel stok:</strong> {nf.format(selectedProduct.currentStock ?? 0)}
                </p>
              )}
              {sourceWarehouseStock != null && sourceWarehouseId !== "" && (
                <p className="stok-manual-hints__line">
                  <strong>Kaynak depodaki stok:</strong> {nf.format(sourceWarehouseStock)}
                </p>
              )}
              {sourceWarehouseStock == null && sourceWarehouseId !== "" && productId != null && (
                <p className="stok-manual-hints__line">
                  <strong>Bilgi:</strong> Kaynak depo stok bilgisi okunamadi. Transfer kontrolu sunucuda yapilacak.
                </p>
              )}
              {sameWarehouseSelected && (
                <p className="stok-manual-hints__line">
                  <strong>Uyarı:</strong> Kaynak ve hedef depo aynı olamaz.
                </p>
              )}
            </div>
          )}

          <div className="stok-manual-form__actions">
            <button type="button" className="btn btn--ghost" onClick={resetForm} disabled={submitting}>
              Formu temizle
            </button>
            <button type="submit" className="btn btn--primary" disabled={submitting || loadingMasters || sameWarehouseSelected}>
              {submitting ? "Transfer ediliyor..." : "Transfer Et"}
            </button>
          </div>
        </form>
      </section>
    </div>
  );
}
