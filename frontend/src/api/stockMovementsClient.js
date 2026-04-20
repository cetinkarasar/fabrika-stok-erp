import { endpoints } from "./endpoints";

/**
 * Eski backend surumu: /stock-movements, /products, /warehouses yok (404).
 * Bu modul once yeni REST'i dener; 404 ise /stokhareketleri, /urunler, /depolar ile uyumlar.
 */

function movementRowType(hareketTipi) {
  const h = (hareketTipi || "").trim().toUpperCase();
  if (h === "CIKIS" || h === "ÇIKIŞ" || h === "OUT") return "OUT";
  if (h === "SAYIM_DUZELTME" || h === "SAYIM DÜZELTME" || h === "DUZELTME" || h === "DÜZELTME") return "ADJUSTMENT";
  return "IN";
}

function sameId(a, b) {
  if (a == null || b == null) return false;
  return Number(a) === Number(b);
}

function extractAdjustmentQuantities(description) {
  const text = String(description || "");
  const m = text.match(/eski\s*=\s*(-?\d+)\s*,\s*yeni\s*=\s*(-?\d+)/i);
  if (!m) return { oldQuantity: null, newQuantity: null };
  return {
    oldQuantity: Number(m[1]),
    newQuantity: Number(m[2]),
  };
}

function mapLegacyMovement(r, products, warehouses) {
  const pMeta = products.find((p) => sameId(p.id, r.urunId));
  const wMeta = warehouses.find((w) => sameId(w.id, r.depoId));
  const mov = movementRowType(r.hareketTipi);
  const depoAdi = wMeta?.name ?? null;
  let movementAt = null;
  if (r.tarih != null) {
    const d = new Date(r.tarih);
    if (!Number.isNaN(d.getTime())) movementAt = d.toISOString();
  }
  const adjustment = extractAdjustmentQuantities(r.aciklama);
  return {
    id: r.id,
    movementAt,
    productId: r.urunId,
    productBarcode: pMeta?.barcode ?? null,
    productName: pMeta?.name ?? null,
    movementType: mov,
    quantity: r.miktar,
    sourceWarehouseName: mov === "IN" ? "External" : mov === "ADJUSTMENT" ? "-" : depoAdi,
    targetWarehouseName: mov === "IN" ? depoAdi : mov === "ADJUSTMENT" ? "-" : "External",
    createdByPersonnelId: r.personelId ?? null,
    createdByPersonnelName: r.personelAdSoyad ?? r.olusturanUsername ?? null,
    createdByUsername: r.olusturanUsername ?? null,
    description: r.aciklama ?? null,
    adjustmentOldQuantity: adjustment.oldQuantity,
    adjustmentNewQuantity: adjustment.newQuantity,
  };
}

function filterClientLegacy(raw, filter) {
  return raw.filter((r) => {
    if (filter.warehouseId && !sameId(r.depoId, filter.warehouseId)) return false;
    if (filter.productId != null && !sameId(r.urunId, filter.productId)) return false;
    if (filter.createdByUsername) {
      const actor = (r.olusturanUsername || "").toLowerCase();
      if (actor !== String(filter.createdByUsername).toLowerCase()) return false;
    }
    if (filter.movementType) {
      if (movementRowType(r.hareketTipi) !== filter.movementType) return false;
    }
    if (filter.startDate || filter.endDate) {
      if (r.tarih == null) return false;
      const key = new Date(r.tarih).toISOString().slice(0, 10);
      if (filter.startDate && key < filter.startDate) return false;
      if (filter.endDate && key > filter.endDate) return false;
    }
    return true;
  });
}

function sortByMovementAtDesc(rows) {
  return [...rows].sort((a, b) => {
    const ta = new Date(a.movementAt || 0).getTime();
    const tb = new Date(b.movementAt || 0).getTime();
    return tb - ta;
  });
}

async function loadProducts(axios) {
  try {
    const { data } = await axios.get(endpoints.products);
    return (Array.isArray(data) ? data : []).map((p) => ({
      id: p.id,
      name: p.name,
      barcode: p.barcode ?? null,
      currentStock: p.currentStock != null ? Number(p.currentStock) : 0,
    }));
  } catch (e) {
    if (e.response?.status !== 404) throw e;
    const { data } = await axios.get(endpoints.urunler);
    return (Array.isArray(data) ? data : []).map((u) => ({
      id: u.id,
      name: u.urunAdi,
      barcode: u.barkod ?? null,
      currentStock: u.mevcutStok != null ? Number(u.mevcutStok) : 0,
    }));
  }
}

async function loadWarehouses(axios) {
  try {
    const { data } = await axios.get(endpoints.warehouses);
    return (Array.isArray(data) ? data : []).map((w) => ({
      id: w.id,
      name: w.name,
      anaDepo: Boolean(w.anaDepo),
      kapasite: w.kapasite != null ? Number(w.kapasite) : null,
      mevcutDoluluk: w.mevcutDoluluk != null ? Number(w.mevcutDoluluk) : 0,
    }));
  } catch (e) {
    if (e.response?.status !== 404) throw e;
    const { data } = await axios.get(endpoints.depolar);
    return (Array.isArray(data) ? data : []).map((d) => ({
      id: d.id,
      name: d.depoAdi,
      anaDepo: Boolean(d.anaDepo),
      kapasite: d.kapasite != null ? Number(d.kapasite) : null,
      mevcutDoluluk: d.mevcutDoluluk != null ? Number(d.mevcutDoluluk) : 0,
    }));
  }
}

export async function fetchMastersForStockPage(axios) {
  const [products, warehouses] = await Promise.all([loadProducts(axios), loadWarehouses(axios)]);
  let personnel = [];
  try {
    const { data } = await axios.get(endpoints.sorumlular);
    personnel = Array.isArray(data) ? data : [];
  } catch {
    personnel = [];
  }
  return { products, warehouses, personnel };
}

function enrichMovementRowFromCatalog(row, products) {
  if (!row) return row;
  const adjustment = extractAdjustmentQuantities(row.description);
  const baseRow = {
    ...row,
    adjustmentOldQuantity: row.adjustmentOldQuantity ?? adjustment.oldQuantity,
    adjustmentNewQuantity: row.adjustmentNewQuantity ?? adjustment.newQuantity,
  };
  if (!Array.isArray(products) || products.length === 0) return baseRow;
  const pid = row.productId;
  const needsName = row.productName == null || String(row.productName).trim() === "";
  const needsBc = row.productBarcode == null || String(row.productBarcode).trim() === "";
  if (pid == null || (!needsName && !needsBc)) return baseRow;
  const pMeta = products.find((p) => sameId(p.id, pid));
  if (!pMeta) return baseRow;
  return {
    ...baseRow,
    productName: needsName ? pMeta.name ?? baseRow.productName : baseRow.productName,
    productBarcode: needsBc ? pMeta.barcode ?? baseRow.productBarcode : baseRow.productBarcode,
  };
}

export function buildMovementParams(filter) {
  const params = {};
  if (filter.startDate) params.startDate = filter.startDate;
  if (filter.endDate) params.endDate = filter.endDate;
  if (filter.movementType) params.movementType = filter.movementType;
  if (filter.warehouseId) params.warehouseId = Number(filter.warehouseId);
  if (filter.productId != null) params.productId = filter.productId;
  if (filter.createdByUsername) params.createdByUsername = String(filter.createdByUsername).trim();
  return params;
}

export async function fetchStockMovementsForUi(axios, filter, masters) {
  const params = buildMovementParams(filter);

  try {
    const { data } = await axios.get(endpoints.reportsMovements, { params });
    const rows = Array.isArray(data) ? data : [];
    return rows.map((r) => enrichMovementRowFromCatalog(r, masters.products));
  } catch (e) {
    if (e.response?.status !== 404) throw e;
    try {
      const { data } = await axios.get(endpoints.stockMovements, { params });
      const rows = Array.isArray(data) ? data : [];
      return rows.map((r) => enrichMovementRowFromCatalog(r, masters.products));
    } catch (e2) {
      if (e2.response?.status !== 404) throw e2;
      const { data } = await axios.get(endpoints.stokhareketleri);
      const raw = Array.isArray(data) ? data : [];
      const filtered = filterClientLegacy(raw, filter);
      const mapped = filtered.map((r) => mapLegacyMovement(r, masters.products, masters.warehouses));
      return sortByMovementAtDesc(mapped);
    }
  }
}
