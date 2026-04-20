import React, { useEffect, useState } from "react";

export default function StockAdjustmentModal({ open, row, onClose, onSubmit }) {
  const [actualQuantity, setActualQuantity] = useState("");
  const [reason, setReason] = useState("");

  useEffect(() => {
    if (!open || !row) {
      return;
    }
    setActualQuantity(row.mevcutStok ?? 0);
    setReason("");
  }, [open, row]);

  if (!open || !row) {
    return null;
  }

  function handleSubmit(e) {
    e.preventDefault();
    onSubmit({
      productId: row.id,
      actualQuantity: Number(actualQuantity),
      reason: String(reason || "").trim(),
    });
  }

  return (
    <div className="modal-backdrop" role="presentation" onClick={onClose}>
      <div className="modal" role="dialog" aria-modal="true" onClick={(ev) => ev.stopPropagation()}>
        <div className="modal__head">
          <h2>Sayım ve Stok Düzeltme</h2>
          <button type="button" className="modal__close" onClick={onClose} aria-label="Kapat">
            ×
          </button>
        </div>
        <form onSubmit={handleSubmit} className="modal__form">
          <label className="field">
            <span>Ürün</span>
            <input value={row.urunAdi ?? ""} disabled />
          </label>
          <label className="field">
            <span>Mevcut Miktar (sistemde)</span>
            <input value={row.mevcutStok ?? 0} disabled />
          </label>
          <label className="field">
            <span>Gerçek Miktar (rafta)</span>
            <input
              type="number"
              min={0}
              value={actualQuantity}
              onChange={(e) => setActualQuantity(e.target.value)}
              required
            />
          </label>
          <label className="field">
            <span>Açıklama (zorunlu)</span>
            <textarea
              className="textarea"
              rows={3}
              value={reason}
              onChange={(e) => setReason(e.target.value)}
              placeholder="Sayım farkının sebebi (hasar, yanlış sayım, kayıp vb.)"
              required
            />
          </label>
          <div className="modal__actions">
            <button type="button" className="btn btn--ghost" onClick={onClose}>
              Vazgeç
            </button>
            <button type="submit" className="btn btn--primary">
              Sayım Kaydet
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
