/**
 * Backend API tabani ve path sabitleri (tek yerden yonetim).
 * Gelistirme (npm run dev): bos taban; Vite proxy istekleri 8080'e iletir.
 * VITE_API_BASE_URL doluysa o adres kullanilir (uretim / ozel ortam).
 */
const envUrl = import.meta.env.VITE_API_BASE_URL;
export const API_BASE_URL =
  envUrl != null && String(envUrl).trim() !== ""
    ? String(envUrl).replace(/\/$/, "")
    : import.meta.env.DEV
      ? ""
      : "http://localhost:8080";

export const endpoints = {
  dashboardSummary: "/api/dashboard/summary",
  dashboardStockTrends: "/api/dashboard/stock-trends",
  notificationsCriticalStocks: "/api/notifications/critical-stocks",
  notificationsAcknowledge: "/api/notifications/critical-stocks/acknowledge",
  notificationsAcknowledgeAll: "/api/notifications/critical-stocks/acknowledge-all",
  urunler: "/urunler",
  urunQrCode: (id) => `/api/urunler/${id}/qrcode`,
  urunlerDusukStok: "/urunler/dusuk-stok",
  urun: (id) => `/urunler/${id}`,
  depolar: "/depolar",
  depo: (id) => `/depolar/${id}`,
  depoUrunStoku: (depoId, urunId) => `/depolar/${depoId}/urun-stoklari/${urunId}`,
  sorumlular: "/sorumlular",
  stockMovements: "/stock-movements",
  stockMovementAdjustment: "/stock-movements/adjustment",
  warehouseTransfers: "/warehouse-transfers",
  stokhareketleri: "/stokhareketleri",
  products: "/products",
  warehouses: "/warehouses",
  reportsMovements: "/api/reports/movements",
  reportsExcel: "/api/reports/export/excel",
  reportsPdf: "/api/reports/export/pdf",
};
