/** API'de barkod yok; liste gorunumu icin id'den sabit uzunluklu gosterim. */
export function idToBarkodDisplay(id) {
  if (id == null) return "—";
  const n = Number(id);
  if (!Number.isFinite(n) || n < 0) return "—";
  return String(1_000_000_000_000 + n).slice(1);
}

export function isDusukStok(row) {
  const min = row?.minimumStok;
  const cur = row?.mevcutStok;
  if (min == null || cur == null) return false;
  return cur <= min;
}
