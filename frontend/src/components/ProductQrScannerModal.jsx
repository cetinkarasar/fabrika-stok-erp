import React, { useEffect, useMemo, useRef, useState } from "react";
import { useToast } from "../context/ToastContext";

const SCAN_BOX = { width: 250, height: 250 };

export default function ProductQrScannerModal({ open, onClose, onScan }) {
  const { showToast } = useToast();
  const [status, setStatus] = useState("Kamera hazirlaniyor...");
  const [cameraError, setCameraError] = useState("");
  const scannerRef = useRef(null);
  const scannedRef = useRef(false);

  const containerId = useMemo(
    () => `qr-reader-${typeof crypto !== "undefined" && crypto.randomUUID ? crypto.randomUUID() : Date.now()}`,
    []
  );

  useEffect(() => {
    if (!open) {
      return;
    }

    let cancelled = false;
    scannedRef.current = false;
    setCameraError("");
    setStatus("Kamera aciliyor...");

    async function startScanner() {
      try {
        const host = window.location?.hostname || "";
        const isLocalhost = host === "localhost" || host === "127.0.0.1" || host === "::1";
        if (!window.isSecureContext && !isLocalhost) {
          throw new Error("Kamera için HTTPS gerekli. Localhost dışından erişiyorsanız siteyi HTTPS ile açın.");
        }
        if (!navigator.mediaDevices?.getUserMedia) {
          throw new Error("Bu cihaz/tarayici kamera erisimini desteklemiyor.");
        }

        // İzni önce burada tetikleyip kullanıcıya daha net hata mesajı verelim.
        const stream = await navigator.mediaDevices.getUserMedia({ video: { facingMode: "environment" } });
        stream.getTracks().forEach((t) => t.stop());

        const { Html5Qrcode } = await import("html5-qrcode");
        if (cancelled) return;

        const scanner = new Html5Qrcode(containerId);
        scannerRef.current = scanner;

        await scanner.start(
          { facingMode: "environment" },
          {
            fps: 10,
            qrbox: SCAN_BOX,
            aspectRatio: 1,
          },
          (decodedText) => {
            if (scannedRef.current) return;
            scannedRef.current = true;
            setStatus("QR algilandi.");
            onScan(decodedText);
          },
          () => {
            // Sürekli gelen decode hatalarını sessiz geçiyoruz.
          }
        );
        if (!cancelled) {
          setStatus("QR kodu kameraya gösterin.");
        }
      } catch (err) {
        if (cancelled) return;
        const message = String(err?.message || err || "Kamera acilamadi.");
        setCameraError(message);
        setStatus("Tarama baslatilamadi.");
        showToast(message, "error");
      }
    }

    startScanner();

    return () => {
      cancelled = true;
      const s = scannerRef.current;
      scannerRef.current = null;
      if (s) {
        s.stop()
          .catch(() => null)
          .finally(() => {
            s.clear().catch(() => null);
          });
      }
    };
  }, [open, containerId, onScan, showToast]);

  if (!open) return null;

  return (
    <div className="modal-backdrop" role="presentation" onClick={onClose}>
      <div className="modal qr-scan-modal" role="dialog" aria-modal="true" onClick={(e) => e.stopPropagation()}>
        <div className="modal__head">
          <h2>Barkod Tara</h2>
          <button type="button" className="modal__close" onClick={onClose} aria-label="Kapat">
            ×
          </button>
        </div>

        <div className="qr-scan-modal__body">
          <div id={containerId} className="qr-scan-modal__reader" />
          <p className="qr-scan-modal__status">{status}</p>
          {cameraError && <p className="state state--error">{cameraError}</p>}
        </div>
      </div>
    </div>
  );
}
