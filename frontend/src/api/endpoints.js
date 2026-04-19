/**
 * Backend API tabani ve path sabitleri (tek yerden yonetim).
 * Gelistirme (npm run dev): bos taban; Vite proxy istekleri 8080'e iletir — dogrudan :8080
 * kullanmak CORS + OPTIONS preflight ile "No static resource ..." hatasina yol acabiliyordu.
 * Production: VITE_API_BASE_URL veya varsayilan localhost:8080.
 */
export const API_BASE_URL = import.meta.env.DEV
  ? ""
  : import.meta.env.VITE_API_BASE_URL?.replace(/\/$/, "") || "http://localhost:8080";

export const endpoints = {
  urunler: "/urunler",
  urunlerDusukStok: "/urunler/dusuk-stok",
  urun: (id) => `/urunler/${id}`,
  depolar: "/depolar",
  depo: (id) => `/depolar/${id}`,
  depoUrunTasima: (depoId) => `/depolar/${depoId}/urun-tasima`,
  sorumlular: "/sorumlular",
};
