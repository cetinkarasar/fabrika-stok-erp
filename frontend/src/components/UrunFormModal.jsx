import React, { useEffect, useState } from "react";

const emptyForm = {
  urunAdi: "",
  kategori: "",
  birim: "Adet",
  mevcutStok: 0,
  minimumStok: 0,
  birimFiyat: 0,
};

export default function UrunFormModal({ open, mode, initial, onClose, onSubmit }) {
  const [form, setForm] = useState(emptyForm);

  useEffect(() => {
    if (!open) return;
    if (mode === "edit" && initial) {
      setForm({
        urunAdi: initial.urunAdi ?? "",
        kategori: initial.kategori ?? "",
        birim: initial.birim ?? "Adet",
        mevcutStok: initial.mevcutStok ?? 0,
        minimumStok: initial.minimumStok ?? 0,
        birimFiyat: initial.birimFiyat ?? 0,
      });
    } else {
      setForm(emptyForm);
    }
  }, [open, mode, initial]);

  if (!open) return null;

  function handleChange(e) {
    const { name, value, type } = e.target;
    setForm((prev) => ({
      ...prev,
      [name]: type === "number" ? (value === "" ? "" : Number(value)) : value,
    }));
  }

  function handleSubmit(e) {
    e.preventDefault();
    const payload = {
      urunAdi: String(form.urunAdi).trim(),
      kategori: String(form.kategori).trim() || null,
      birim: String(form.birim).trim() || "Adet",
      mevcutStok: form.mevcutStok === "" ? 0 : Number(form.mevcutStok),
      minimumStok: form.minimumStok === "" ? null : Number(form.minimumStok),
      birimFiyat: form.birimFiyat === "" ? null : Number(form.birimFiyat),
    };
    onSubmit(payload);
  }

  return (
    <div className="modal-backdrop" role="presentation" onClick={onClose}>
      <div className="modal" role="dialog" aria-modal="true" onClick={(ev) => ev.stopPropagation()}>
        <div className="modal__head">
          <h2>{mode === "edit" ? "Ürünü düzenle" : "Yeni ürün"}</h2>
          <button type="button" className="modal__close" onClick={onClose} aria-label="Kapat">
            ×
          </button>
        </div>
        <form onSubmit={handleSubmit} className="modal__form">
          <label className="field">
            <span>Ürün adı</span>
            <input name="urunAdi" value={form.urunAdi} onChange={handleChange} required />
          </label>
          <label className="field">
            <span>Kategori</span>
            <input name="kategori" value={form.kategori} onChange={handleChange} />
          </label>
          <label className="field">
            <span>Birim</span>
            <input name="birim" value={form.birim} onChange={handleChange} />
          </label>
          <div className="field-row">
            <label className="field">
              <span>Mevcut stok</span>
              <input type="number" name="mevcutStok" value={form.mevcutStok} onChange={handleChange} min={0} />
            </label>
            <label className="field">
              <span>Kritik seviye</span>
              <input type="number" name="minimumStok" value={form.minimumStok} onChange={handleChange} min={0} />
            </label>
          </div>
          <label className="field">
            <span>Birim fiyat</span>
            <input type="number" step="0.01" name="birimFiyat" value={form.birimFiyat} onChange={handleChange} min={0} />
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
