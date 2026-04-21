import React, { useEffect, useState } from "react";
import axiosClient from "../api/axiosClient";
import { endpoints } from "../api/endpoints";
import { useToast } from "../context/ToastContext";

export default function ProductQrModal({ open, row, onClose }) {
  const { showToast } = useToast();
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [qrUrl, setQrUrl] = useState("");

  useEffect(() => {
    let active = true;
    let objectUrl = "";

    async function loadQr() {
      if (!open || !row?.id) return;
      setLoading(true);
      setError("");
      setQrUrl("");
      try {
        const { data } = await axiosClient.get(endpoints.urunQrCode(row.id), { responseType: "blob" });
        objectUrl = URL.createObjectURL(data);
        if (!active) return;
        setQrUrl(objectUrl);
      } catch (err) {
        if (!active) return;
        const msg = err?.response?.data?.message || "QR kod yuklenemedi.";
        setError(msg);
        showToast(msg, "error");
      } finally {
        if (active) setLoading(false);
      }
    }

    loadQr();

    return () => {
      active = false;
      if (objectUrl) URL.revokeObjectURL(objectUrl);
      document.body.classList.remove("qr-print-mode");
    };
  }, [open, row?.id]);

  if (!open || !row) return null;

  function handlePrint() {
    document.body.classList.add("qr-print-mode");
    window.print();
    window.setTimeout(() => {
      document.body.classList.remove("qr-print-mode");
    }, 300);
  }

  return (
    <div className="modal-backdrop" role="presentation" onClick={onClose}>
      <div className="modal qr-modal" role="dialog" aria-modal="true" onClick={(ev) => ev.stopPropagation()}>
        <div className="modal__head no-print">
          <h2>Urun Etiketi: {row.urunAdi || `Urun #${row.id}`}</h2>
          <button type="button" className="modal__close" onClick={onClose} aria-label="Kapat">
            ×
          </button>
        </div>

        <div className="qr-modal__body qr-print-area">
          <div className="qr-print-title">{row.urunAdi || `Urun #${row.id}`}</div>
          {loading && (
            <div className="qr-loading" aria-live="polite">
              <div className="qr-spinner" aria-hidden />
              <span>QR kod yukleniyor...</span>
            </div>
          )}

          {!loading && error && <div className="state state--error">{error}</div>}

          {!loading && !error && qrUrl && (
            <>
              <img src={qrUrl} alt={`${row.urunAdi || "Urun"} QR kodu`} className="qr-image" />
              <div className="qr-meta">Barkod: {row.barkod || "-"}</div>
              <div className="qr-meta">Kategori: {row.kategori || "-"}</div>
            </>
          )}
        </div>

        <div className="modal__actions no-print">
          <button type="button" className="btn btn--ghost" onClick={onClose}>
            Kapat
          </button>
          <button type="button" className="btn btn--primary" onClick={handlePrint} disabled={loading || Boolean(error) || !qrUrl}>
            Yazdir
          </button>
        </div>
      </div>
    </div>
  );
}
