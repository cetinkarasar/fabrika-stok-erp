package com.erp.fabrika.service;

import com.erp.fabrika.dto.ProductOptionDto;
import com.erp.fabrika.entity.urun;
import com.erp.fabrika.exception.ResourceNotFoundException;
import com.erp.fabrika.repository.UrunRepository;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class UrunService {

    private final UrunRepository urunRepository;
    private final AuditLogService auditLogService;

    // Ürün deposu ve audit servisini enjekte eder.
    public UrunService(UrunRepository urunRepository, AuditLogService auditLogService) {
        this.urunRepository = urunRepository;
        this.auditLogService = auditLogService;
    }

    // Tüm ürün kayıtlarını listeler.
    public List<urun> getAll() {
        return urunRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<ProductOptionDto> listProductOptions() {
        return urunRepository.findAll(Sort.by(Sort.Order.asc("urunAdi"))).stream()
                .map(u -> {
                    ProductOptionDto dto = new ProductOptionDto();
                    dto.setId(u.getId());
                    dto.setName(u.getUrunAdi());
                    dto.setBarcode(u.getBarkod());
                    dto.setCurrentStock(u.getMevcutStok());
                    return dto;
                })
                .collect(Collectors.toList());
    }

    // Id ile ürün döner; yoksa ResourceNotFoundException fırlatır.
    public urun getById(Long id) {
        return urunRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Urun bulunamadi. id=" + id));
    }

    @Transactional
    public String getOrCreateBarcode(Long productId) {
        urun product = getById(productId);
        if (StringUtils.hasText(product.getBarkod())) {
            return product.getBarkod().trim();
        }
        ensureBarcode(product);
        urunRepository.save(product);
        return product.getBarkod();
    }

    // Minimum stok tanımlı ve mevcut stok minimumun altında olan ürünleri filtreler.
    public List<urun> getDusukStokUrunleri() {
        return urunRepository.findAll().stream()
                .filter(this::isDusukStok)
                .collect(Collectors.toList());
    }

    // Doğrulama ve stok alan normalizasyonu sonrası ürünü kaydeder ve CREATE audit yazar.
    @Transactional
    public urun create(urun urun) {
        validateUrun(urun, false);
        normalizeStokAlanlari(urun);
        ensureBarcode(urun);
        urun saved = urunRepository.save(urun);
        auditLogService.log("CREATE", "Urun", saved.getId(), "Urun olusturuldu: " + saved.getUrunAdi());
        return saved;
    }

    // Mevcut kaydı bulur, istek gövdesindeki alanlarla günceller, stok doğrular, kaydeder ve UPDATE audit yazar.
    @Transactional
    public urun update(Long id, urun urun) {
        urun existing = getById(id);
        validateUrun(urun, true);
        existing.setUrunAdi(urun.getUrunAdi());
        existing.setBarkod(urun.getBarkod());
        existing.setKategori(urun.getKategori());
        existing.setBirim(urun.getBirim());
        existing.setMinimumStok(urun.getMinimumStok());
        existing.setBirimFiyat(urun.getBirimFiyat());
        if (urun.getMevcutStok() != null) {
            existing.setMevcutStok(urun.getMevcutStok());
        }
        normalizeStokAlanlari(existing);
        if (StringUtils.hasText(urun.getBarkod())) {
            existing.setBarkod(urun.getBarkod().trim());
        } else {
            ensureBarcode(existing);
        }
        urun saved = urunRepository.save(existing);
        auditLogService.log("UPDATE", "Urun", saved.getId(), "Urun guncellendi.");
        return saved;
    }

    // Ürünü siler ve DELETE audit yazar.
    @Transactional
    public void delete(Long id) {
        urun existing = getById(id);
        urunRepository.delete(existing);
        auditLogService.log("DELETE", "Urun", id, "Urun silindi: " + existing.getUrunAdi());
    }

    // Ürünün minimum stok eşiğinin altında olup olmadığını kontrol eder (boolean).
    private boolean isDusukStok(urun u) {
        if (u.getMinimumStok() == null) {
            return false;
        }
        int mevcut = u.getMevcutStok() == null ? 0 : u.getMevcutStok();
        return mevcut < u.getMinimumStok();
    }

    // Ürün adı, id kuralı, minimum stok ve birim fiyat doğrulaması yapar.
    private void validateUrun(urun urun, boolean update) {
        if (urun == null) {
            throw new IllegalArgumentException("Urun bos olamaz.");
        }
        if (!StringUtils.hasText(urun.getUrunAdi())) {
            throw new IllegalArgumentException("Urun adi zorunludur.");
        }
        if (!update && urun.getId() != null) {
            throw new IllegalArgumentException("Yeni urun kaydinda id gonderilmemelidir.");
        }
        if (urun.getMinimumStok() != null && urun.getMinimumStok() < 0) {
            throw new IllegalArgumentException("Minimum stok negatif olamaz.");
        }
        if (urun.getBirimFiyat() != null && urun.getBirimFiyat() < 0) {
            throw new IllegalArgumentException("Birim fiyat negatif olamaz.");
        }
    }

    // Mevcut stok null ise sıfırlar; negatifse hata fırlatır.
    private void normalizeStokAlanlari(urun u) {
        if (u.getMevcutStok() == null) {
            u.setMevcutStok(0);
        }
        if (u.getMevcutStok() < 0) {
            throw new IllegalArgumentException("Mevcut stok negatif olamaz.");
        }
    }

    private void ensureBarcode(urun u) {
        if (StringUtils.hasText(u.getBarkod())) {
            u.setBarkod(u.getBarkod().trim());
            return;
        }
        u.setBarkod(generateUnique13DigitBarcode());
    }

    private String generateUnique13DigitBarcode() {
        for (int i = 0; i < 40; i++) {
            long value = ThreadLocalRandom.current().nextLong(1_000_000_000_000L, 10_000_000_000_000L);
            String candidate = Long.toString(value);
            if (!urunRepository.existsByBarkod(candidate)) {
                return candidate;
            }
        }
        throw new IllegalStateException("Benzersiz barkod üretilemedi. Tekrar deneyin.");
    }
}
