package com.erp.fabrika.service;

import com.erp.fabrika.entity.Depo;
import com.erp.fabrika.entity.DepoUrunStok;
import com.erp.fabrika.exception.ResourceNotFoundException;
import com.erp.fabrika.repository.DepoRepository;
import com.erp.fabrika.repository.DepoUrunStokRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class DepoService {

    private final DepoRepository depoRepository;
    private final DepoUrunStokRepository depoUrunStokRepository;
    private final AuditLogService auditLogService;

    // Depo, depo-ürün stoku ve audit bağımlılıklarını enjekte eder.
    public DepoService(
            DepoRepository depoRepository,
            DepoUrunStokRepository depoUrunStokRepository,
            AuditLogService auditLogService
    ) {
        this.depoRepository = depoRepository;
        this.depoUrunStokRepository = depoUrunStokRepository;
        this.auditLogService = auditLogService;
    }

    // Tüm depo kayıtlarını veritabanından listeler.
    public List<Depo> getAll() {
        return depoRepository.findAll();
    }

    // Id ile tek depo döner; yoksa ResourceNotFoundException fırlatır.
    public Depo getById(Long id) {
        return depoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Depo bulunamadi. id=" + id));
    }

    // Doğrulama yapar, depoyu kaydeder ve CREATE audit kaydı yazar.
    @Transactional
    public Depo create(Depo depo) {
        validateDepo(depo, false);
        Depo saved = depoRepository.save(depo);
        auditLogService.log("CREATE", "Depo", saved.getId(), "Depo olusturuldu: " + saved.getDepoAdi());
        return saved;
    }

    // Mevcut depoyu bulur, alanları günceller, kaydeder ve UPDATE audit yazar.
    @Transactional
    public Depo update(Long id, Depo depo) {
        Depo existing = getById(id);
        validateDepo(depo, true);
        existing.setDepoAdi(depo.getDepoAdi());
        existing.setAdres(depo.getAdres());
        Depo saved = depoRepository.save(existing);
        auditLogService.log("UPDATE", "Depo", saved.getId(), "Depo guncellendi.");
        return saved;
    }

    // Depoda ürün stok satırı varsa silmeyi reddeder; yoksa depoyu siler ve DELETE audit yazar.
    @Transactional
    public void delete(Long id) {
        Depo existing = getById(id);
        long stokSatirlari = depoUrunStokRepository.countByDepo_Id(id);
        if (stokSatirlari > 0) {
            throw new IllegalArgumentException(
                    "Depoda urun stok satirlari bulunuyor. Once stoklari tasiyin veya sifirlayin. depoId=" + id
            );
        }
        depoRepository.delete(existing);
        auditLogService.log("DELETE", "Depo", id, "Depo silindi: " + existing.getDepoAdi());
    }

    // Depo varlığını doğrular; o depodaki tüm depo-ürün stok satırlarını ürün id sırasına göre listeler.
    public List<DepoUrunStok> listDepoUrunStoklari(Long depoId) {
        getById(depoId);
        return depoUrunStokRepository.findByDepo_IdOrderByUrun_Id(depoId);
    }

    // Depo ve (depo, ürün) çifti için tek stok satırını döner; yoksa not found fırlatır.
    public DepoUrunStok getDepoUrunStoku(Long depoId, Long urunId) {
        getById(depoId);
        return depoUrunStokRepository.findByDepoIdAndUrunId(depoId, urunId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Depo urun stoku bulunamadi. depoId=" + depoId + ", urunId=" + urunId
                ));
    }

    // Depo adı ve oluşturma kurallarını kontrol eder; ihlalde IllegalArgumentException fırlatır.
    private void validateDepo(Depo depo, boolean update) {
        if (depo == null) {
            throw new IllegalArgumentException("Depo bos olamaz.");
        }
        if (!StringUtils.hasText(depo.getDepoAdi())) {
            throw new IllegalArgumentException("Depo adi zorunludur.");
        }
        if (!update && depo.getId() != null) {
            throw new IllegalArgumentException("Yeni depo kaydinda id gonderilmemelidir.");
        }
    }
}
