/**
 * Backend API tabani.
 * Gelistirme: VITE_API_BASE_URL bos ise istekler ayni origin (Vite proxy /api -> 8080).
 * Dolu ise dogrudan o adrese gider (or. http://localhost:8080).
 */
const envUrl = import.meta.env.VITE_API_BASE_URL;
export const API_BASE_URL =
  envUrl != null && String(envUrl).trim() !== ""
    ? String(envUrl).replace(/\/$/, "")
    : import.meta.env.DEV
      ? ""
      : "http://localhost:8080";

export const endpoints = {
  urunler: "/urunler",
  urunlerDusukStok: "/urunler/dusuk-stok",
  urun: (id) => `/urunler/${id}`,
};
