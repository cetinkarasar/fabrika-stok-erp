const urunler = [
  { id: 1, ad: "Celik Levha 2mm", fiyat: 1250 },
  { id: 2, ad: "Hidrolik Yag", fiyat: 980 },
  { id: 3, ad: "Sanayi Boyasi", fiyat: 420 },
  { id: 4, ad: "Transmission Yagi", fiyat: 760 },
  { id: 5, ad: "Aluminyum Profil", fiyat: 510 }
];

const depolar = [
  { id: 1, ad: "Hammadde Deposu" },
  { id: 2, ad: "Yari Mamul Deposu" },
  { id: 3, ad: "Bitmis Urun Deposu" }
];

const stoklar = [
  { id: 1, miktar: 35, urunId: 1, depoId: 1 },
  { id: 2, miktar: 10, urunId: 2, depoId: 1 },
  { id: 3, miktar: 225, urunId: 3, depoId: 2 },
  { id: 4, miktar: 8, urunId: 4, depoId: 1 },
  { id: 5, miktar: 110, urunId: 5, depoId: 3 }
];

const stokHareketleri = [
  { id: 1, miktar: 80, tip: "giris", stokId: 1 },
  { id: 2, miktar: 20, tip: "cikis", stokId: 1 },
  { id: 3, miktar: 50, tip: "giris", stokId: 3 },
  { id: 4, miktar: 40, tip: "cikis", stokId: 3 },
  { id: 5, miktar: 15, tip: "giris", stokId: 2 },
  { id: 6, miktar: 9, tip: "cikis", stokId: 4 },
  { id: 7, miktar: 20, tip: "giris", stokId: 5 },
  { id: 8, miktar: 10, tip: "cikis", stokId: 5 },
  { id: 9, miktar: 15, tip: "giris", stokId: 4 },
  { id: 10, miktar: 5, tip: "cikis", stokId: 2 }
];

function paraYazdir(tutar) {
  return new Intl.NumberFormat("tr-TR", {
    style: "currency",
    currency: "TRY",
    maximumFractionDigits: 0
  }).format(tutar);
}

function hesaplaToplamStokDegeri() {
  return stoklar.reduce((toplam, stok) => {
    const urun = urunler.find((u) => u.id === stok.urunId);
    return toplam + (urun ? urun.fiyat * stok.miktar : 0);
  }, 0);
}

function kritikStoklariGetir(limit = 20) {
  return stoklar
    .filter((stok) => stok.miktar < limit)
    .map((stok) => {
      const urun = urunler.find((u) => u.id === stok.urunId);
      return {
        urunId: urun?.id,
        urunAd: urun?.ad || "Bilinmiyor",
        miktar: stok.miktar
      };
    });
}

function depoBazliDagilim() {
  return depolar.map((depo) => {
    const toplam = stoklar
      .filter((stok) => stok.depoId === depo.id)
      .reduce((sum, stok) => {
        const urun = urunler.find((u) => u.id === stok.urunId);
        return sum + (urun ? urun.fiyat * stok.miktar : 0);
      }, 0);
    return { depoAd: depo.ad, deger: toplam };
  });
}

function stokHareketBarVerisi() {
  const giris = stokHareketleri.filter((h) => h.tip === "giris").map((h) => h.miktar);
  const cikis = stokHareketleri.filter((h) => h.tip === "cikis").map((h) => h.miktar);
  const birlesik = [];
  const uzunluk = Math.max(giris.length, cikis.length);

  for (let i = 0; i < uzunluk; i += 1) {
    birlesik.push((giris[i] || 0) + (cikis[i] || 0));
  }

  return birlesik.slice(0, 10);
}

function renderDashboard() {
  const toplamDeger = hesaplaToplamStokDegeri();
  const kritikler = kritikStoklariGetir();
  const dagilim = depoBazliDagilim();
  const hareketBarlari = stokHareketBarVerisi();
  const toplamMiktar = stoklar.reduce((s, x) => s + x.miktar, 0);
  const kapasiteVarsayimi = 1000;
  const doluluk = Math.round((toplamMiktar / kapasiteVarsayimi) * 100);

  document.getElementById("toplamDeger").textContent = paraYazdir(toplamDeger);
  document.getElementById("kritikSayisi").textContent = `${kritikler.length} urun`;
  document.getElementById("dolulukOrani").textContent = `%${doluluk}`;

  const kritikTablo = document.getElementById("kritikTablo");
  kritikTablo.innerHTML = kritikler
    .map(
      (item) => `
      <tr>
        <td>UR-${item.urunId}</td>
        <td>${item.urunAd}</td>
        <td>${item.miktar}</td>
        <td><span class="status low">Kritik</span></td>
      </tr>
    `
    )
    .join("");

  const depoDagilim = document.getElementById("depoDagilim");
  depoDagilim.innerHTML = dagilim
    .map(
      (d) => `
      <li>
        <div class="line"><strong>${d.depoAd}</strong><span>${paraYazdir(d.deger)}</span></div>
      </li>
    `
    )
    .join("");

  const maxDeger = Math.max(...hareketBarlari, 1);
  const stokBars = document.getElementById("stokBars");
  stokBars.innerHTML = hareketBarlari
    .map((deger, index) => {
      const yukseklik = Math.max(15, (deger / maxDeger) * 100);
      return `<div class="bar" style="height:${yukseklik}%"><span>Gun ${index + 1}</span></div>`;
    })
    .join("");
}

renderDashboard();
