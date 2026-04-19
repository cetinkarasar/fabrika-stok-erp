package com.erp.fabrika.service;

import com.erp.fabrika.entity.Depo;
import com.erp.fabrika.entity.DepoUrunStok;
import com.erp.fabrika.entity.urun;
import com.erp.fabrika.exception.ResourceNotFoundException;
import com.erp.fabrika.repository.DepoRepository;
import com.erp.fabrika.repository.DepoUrunStokRepository;
import com.erp.fabrika.repository.UrunRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StokYonetimService {

    private final UrunRepository urunRepository;
    private final DepoRepository depoRepository;
    private final DepoUrunStokRepository depoUrunStokRepository;

    // Ürün, depo ve depo-ürün stok depolarını enjekte eder.
    public StokYonetimService(
            UrunRepository urunRepository,
            DepoRepository depoRepository,
            DepoUrunStokRepository depoUrunStokRepository
    ) {
        this.urunRepository = urunRepository;
        this.depoRepository = depoRepository;
        this.depoUrunStokRepository = depoUrunStokRepository;
    }

    /**
     * Depo secili stok hareketi / tedarik: yalnizca depo-urun satiri; depo yoksa yalnizca urun.mevcutStok (depo disi serbest stok).
     * Boylece depoya tasima (urun azalir + depo artar) ile cift sayim olusmaz; depodan cikis urun stoguna dokunmaz.
     */
    @Transactional
    public void applyHareketKonumluDelta(Long depoId, Long urunId, int delta) {
        if (depoId != null) {
            applyDepoStok(depoId, urunId, delta);
        } else {
            applyUrunStok(urunId, delta);
        }
    }

    // Ürünün depo disi (serbest) mevcut stok alanina delta ekler; negatif stok olusursa hata fırlatır.
    @Transactional
    public urun applyUrunStok(Long urunId, int delta) {
        urun urun = urunRepository.findById(urunId)
                .orElseThrow(() -> new ResourceNotFoundException("Urun bulunamadi. id=" + urunId));

        int mevcutStok = urun.getMevcutStok() == null ? 0 : urun.getMevcutStok();
        int yeniStok = mevcutStok + delta;
        if (yeniStok < 0) {
            throw new IllegalArgumentException("Yetersiz stok. Urun id=" + urunId + ", mevcut stok=" + mevcutStok);
        }
        urun.setMevcutStok(yeniStok);
        return urunRepository.save(urun);
    }

    // depoId null ise işlem yapmaz; aksi halde depo-ürün satırında miktarı delta kadar günceller (gerekirse satır oluşturur).
    @Transactional
    public void applyDepoStok(Long depoId, Long urunId, int delta) {
        if (depoId == null) {
            return;
        }
        Depo depo = depoRepository.findById(depoId)
                .orElseThrow(() -> new ResourceNotFoundException("Depo bulunamadi. id=" + depoId));

        DepoUrunStok depoUrunStok = depoUrunStokRepository.findByDepoIdAndUrunId(depoId, urunId)
                .orElseGet(() -> {
                    DepoUrunStok yeni = new DepoUrunStok();
                    yeni.setDepo(depo);
                    urun refUrun = urunRepository.findById(urunId)
                            .orElseThrow(() -> new ResourceNotFoundException("Urun bulunamadi. id=" + urunId));
                    yeni.setUrun(refUrun);
                    yeni.setMiktar(0);
                    return yeni;
                });

        int mevcut = depoUrunStok.getMiktar() == null ? 0 : depoUrunStok.getMiktar();
        int yeni = mevcut + delta;
        if (yeni < 0) {
            throw new IllegalArgumentException("Depo stok yetersiz. Depo id=" + depoId + ", urun id=" + urunId);
        }
        depoUrunStok.setMiktar(yeni);
        depoUrunStokRepository.save(depoUrunStok);
    }
}
