/**
 * Backend API tabani ve path sabitleri (tek yerden yonetim).
 * Gelistirme: .env.development icinde VITE_API_BASE_URL
 */
export const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL?.replace(/\/$/, "") || "http://localhost:8080";

export const endpoints = {
  urunler: "/urunler",
  urunlerDusukStok: "/urunler/dusuk-stok",
  urun: (id) => `/urunler/${id}`,
};
