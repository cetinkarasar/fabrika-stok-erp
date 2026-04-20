import React, { useEffect, useState } from "react";

const emptyForm = {
  tedarikciAdi: "",
  telefon: "",
  email: "",
  adres: "",
};

function normalizeOptional(s) {
  const t = String(s ?? "").trim();
  return t === "" ? null : t;
}

export default function TedarikciFormModal({ open, mode, initial, onClose, onSubmit }) {
  const [form, setForm] = useState(emptyForm);

  useEffect(() => {
    if (!open) return;
    if (mode === "edit" && initial) {
      setForm({
        tedarikciAdi: initial.tedarikciAdi ?? "",
        telefon: initial.telefon ?? "",
        email: initial.email ?? "",
        adres: initial.adres ?? "",
      });
    } else {
      setForm(emptyForm);
    }
  }, [open, mode, initial]);

  if (!open) return null;

  function handleChange(e) {
    const { name, value } = e.target;
    setForm((prev) => ({ ...prev, [name]: value }));
  }

  function handleSubmit(e) {
    e.preventDefault();
    const payload = {
      tedarikciAdi: String(form.tedarikciAdi).trim(),
      telefon: normalizeOptional(form.telefon),
      email: normalizeOptional(form.email),
      adres: normalizeOptional(form.adres),
    };
    onSubmit(payload);
  }

  return (
    <div className="modal-backdrop" role="presentation" onClick={onClose}>
      <div className="modal" role="dialog" aria-modal="true" onClick={(ev) => ev.stopPropagation()}>
        <div className="modal__head">
          <h2>{mode === "edit" ? "Tedarikçiyi düzenle" : "Yeni tedarikçi"}</h2>
          <button type="button" className="modal__close" onClick={onClose} aria-label="Kapat">
            ×
          </button>
        </div>
        <form onSubmit={handleSubmit} className="modal__form">
          <label className="field">
            <span>Firma adı</span>
            <input name="tedarikciAdi" value={form.tedarikciAdi} onChange={handleChange} required autoComplete="organization" />
          </label>
          <label className="field">
            <span>Telefon</span>
            <input name="telefon" value={form.telefon} onChange={handleChange} type="tel" autoComplete="tel" />
          </label>
          <label className="field">
            <span>E-posta</span>
            <input name="email" value={form.email} onChange={handleChange} type="email" autoComplete="email" />
          </label>
          <label className="field">
            <span>Adres</span>
            <textarea name="adres" value={form.adres} onChange={handleChange} rows={3} className="field__textarea" />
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
