import React, { useEffect, useState } from "react";

const emptyForm = {
  isim: "",
  numara: "",
};

function normalizeOptional(s) {
  const t = String(s ?? "").trim();
  return t === "" ? null : t;
}

export default function DepoSorumlusuFormModal({ open, mode, initial, onClose, onSubmit }) {
  const [form, setForm] = useState(emptyForm);

  useEffect(() => {
    if (!open) return;
    if (mode === "edit" && initial) {
      setForm({
        isim: initial.isim ?? "",
        numara: initial.numara ?? "",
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
      isim: String(form.isim).trim(),
      numara: normalizeOptional(form.numara),
    };
    onSubmit(payload);
  }

  return (
    <div className="modal-backdrop" role="presentation" onClick={onClose}>
      <div className="modal" role="dialog" aria-modal="true" onClick={(ev) => ev.stopPropagation()}>
        <div className="modal__head">
          <h2>{mode === "edit" ? "Depo sorumlusunu düzenle" : "Yeni depo sorumlusu"}</h2>
          <button type="button" className="modal__close" onClick={onClose} aria-label="Kapat">
            ×
          </button>
        </div>
        <form onSubmit={handleSubmit} className="modal__form">
          <label className="field">
            <span>İsim</span>
            <input name="isim" value={form.isim} onChange={handleChange} required autoComplete="name" />
          </label>
          <label className="field">
            <span>Numara</span>
            <input name="numara" value={form.numara} onChange={handleChange} placeholder="Sicil, dahili no vb." inputMode="numeric" />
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
