import React, { useEffect, useState } from "react";
import axiosClient from "../api/axiosClient";
import { endpoints } from "../api/endpoints";

const emptyForm = {
  depoAdi: "",
  adres: "",
  kapasite: "",
  sorumluId: "",
  anaDepo: false,
};

export default function DepoFormModal({ open, mode, initial, onClose, onSubmit }) {
  const [form, setForm] = useState(emptyForm);
  const [personel, setPersonel] = useState([]);
  const [loadingPersonel, setLoadingPersonel] = useState(false);

  useEffect(() => {
    if (!open) return;
    if (mode === "edit" && initial) {
      setForm({
        depoAdi: initial.depoAdi ?? "",
        adres: initial.adres ?? "",
        kapasite: initial.kapasite ?? "",
        sorumluId: initial.sorumluId != null ? String(initial.sorumluId) : "",
        anaDepo: Boolean(initial.anaDepo),
      });
    } else {
      setForm(emptyForm);
    }
  }, [open, mode, initial]);

  useEffect(() => {
    if (!open) return;
    let cancelled = false;
    (async () => {
      try {
        setLoadingPersonel(true);
        const { data } = await axiosClient.get(endpoints.sorumlular);
        if (!cancelled) setPersonel(Array.isArray(data) ? data : []);
      } catch {
        if (!cancelled) setPersonel([]);
      } finally {
        if (!cancelled) setLoadingPersonel(false);
      }
    })();
    return () => {
      cancelled = true;
    };
  }, [open]);

  if (!open) return null;

  function handleChange(e) {
    const { name, value, type, checked } = e.target;
    setForm((prev) => ({
      ...prev,
      [name]: type === "checkbox" ? checked : value,
    }));
  }

  function handleSubmit(e) {
    e.preventDefault();
    const sid = form.sorumluId === "" ? null : Number(form.sorumluId);
    const payload = {
      depoAdi: String(form.depoAdi).trim(),
      adres: String(form.adres).trim() || null,
      kapasite: form.kapasite === "" ? null : Number(form.kapasite),
      sorumluId: sid,
      anaDepo: Boolean(form.anaDepo),
    };
    onSubmit(payload);
  }

  return (
    <div className="modal-backdrop" role="presentation" onClick={onClose}>
      <div className="modal modal--wide" role="dialog" aria-modal="true" onClick={(ev) => ev.stopPropagation()}>
        <div className="modal__head">
          <h2>{mode === "edit" ? "Depoyu düzenle" : "Yeni depo"}</h2>
          <button type="button" className="modal__close" onClick={onClose} aria-label="Kapat">
            ×
          </button>
        </div>
        <form onSubmit={handleSubmit} className="modal__form">
          <label className="field">
            <span>Depo adı</span>
            <input name="depoAdi" value={form.depoAdi} onChange={handleChange} required />
          </label>
          <label className="field field--checkbox">
            <span>Ana depo</span>
            <label className="checkbox-row">
              <input type="checkbox" name="anaDepo" checked={form.anaDepo} onChange={handleChange} />
              <span className="checkbox-row__hint">İşaretlenirse bu kayıt ana depo olarak listelenir; aksi halde yan depodur.</span>
            </label>
          </label>
          <label className="field">
            <span>Konum / adres</span>
            <input name="adres" value={form.adres} onChange={handleChange} placeholder="Sokak, ilçe…" />
          </label>
          <label className="field">
            <span>Kapasite (birim)</span>
            <input type="number" name="kapasite" value={form.kapasite} onChange={handleChange} min={0} placeholder="Örn. 15000" />
          </label>
          <label className="field">
            <span>Depo sorumlusu</span>
            <select name="sorumluId" value={form.sorumluId} onChange={handleChange} required disabled={loadingPersonel}>
              <option value="">{loadingPersonel ? "Yükleniyor…" : "Personel seçin"}</option>
              {personel.map((p) => (
                <option key={p.id} value={p.id}>
                  {p.adSoyad ?? `ID ${p.id}`}
                </option>
              ))}
            </select>
          </label>
          <div className="modal__actions">
            <button type="button" className="btn btn--ghost" onClick={onClose}>
              Vazgeç
            </button>
            <button type="submit" className="btn btn--primary">
              Kaydet
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
