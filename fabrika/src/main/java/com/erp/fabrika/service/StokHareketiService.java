package com.erp.fabrika.service;

import com.erp.fabrika.dto.StokHareketiRequestDto;
import com.erp.fabrika.dto.StokHareketiResponseDto;
import com.erp.fabrika.entity.Depo;
import com.erp.fabrika.entity.StokHareketi;
import com.erp.fabrika.entity.Tedarik;
import com.erp.fabrika.entity.urun;
import com.erp.fabrika.exception.ResourceNotFoundException;
import com.erp.fabrika.repository.DepoRepository;
import com.erp.fabrika.repository.StokHareketiRepository;
import com.erp.fabrika.repository.TedarikRepository;
import com.erp.fabrika.repository.UrunRepository;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StokHareketiService {

    private final StokHareketiRepository stokHareketiRepository;
    private final UrunRepository urunRepository;
    private final DepoRepository depoRepository;
    private final TedarikRepository tedarikRepository;
    private final StokYonetimService stokYonetimService;
    private final AuditLogService auditLogService;

    // Stok hareketi ve ilişkili depolar ile stok/audit servislerini enjekte eder.
    public StokHareketiService(
            StokHareketiRepository stokHareketiRepository,
            UrunRepository urunRepository,
            DepoRepository depoRepository,
            TedarikRepository tedarikRepository,
            StokYonetimService stokYonetimService,
            AuditLogService auditLogService
    ) {
        this.stokHareketiRepository = stokHareketiRepository;
        this.urunRepository = urunRepository;
        this.depoRepository = depoRepository;
        this.tedarikRepository = tedarikRepository;
        this.stokYonetimService = stokYonetimService;
        this.auditLogService = auditLogService;
    }

    // Tüm stok hareketlerini DTO listesine çevirerek döner.
    public List<StokHareketiResponseDto> getAll() {
        return stokHareketiRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    // Belirtilen depodaki hareketleri tarihe göre azalan sırada listeler; depo yoksa not found.
    public List<StokHareketiResponseDto> getByDepoId(Long depoId) {
        if (depoId == null) {
            throw new IllegalArgumentException("depoId zorunludur.");
        }
        depoRepository.findById(depoId)
                .orElseThrow(() -> new ResourceNotFoundException("Depo bulunamadi. id=" + depoId));
        return stokHareketiRepository.findByDepo_IdOrderByTarihDesc(depoId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    // Belirtilen ürüne ait hareketleri tarihe göre azalan sırada listeler; ürün yoksa not found.
    public List<StokHareketiResponseDto> getByUrunId(Long urunId) {
        if (urunId == null) {
            throw new IllegalArgumentException("urunId zorunludur.");
        }
        urunRepository.findById(urunId)
                .orElseThrow(() -> new ResourceNotFoundException("Urun bulunamadi. id=" + urunId));
        return stokHareketiRepository.findByUrun_IdOrderByTarihDesc(urunId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    // Depo ve ürün birlikte filtrelenerek hareketleri listeler.
    public List<StokHareketiResponseDto> getByDepoIdAndUrunId(Long depoId, Long urunId) {
        if (depoId == null || urunId == null) {
            throw new IllegalArgumentException("depoId ve urunId birlikte zorunludur.");
        }
        depoRepository.findById(depoId)
                .orElseThrow(() -> new ResourceNotFoundException("Depo bulunamadi. id=" + depoId));
        urunRepository.findById(urunId)
                .orElseThrow(() -> new ResourceNotFoundException("Urun bulunamadi. id=" + urunId));
        return stokHareketiRepository.findByDepo_IdAndUrun_IdOrderByTarihDesc(depoId, urunId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    // Tek stok hareketini DTO olarak döner.
    public StokHareketiResponseDto getById(Long id) {
        return toDto(getEntityById(id));
    }

    // Hareket tipine göre stok deltası hesaplar, ürün ve depo stoklarını günceller, kaydı yazar ve CREATE audit ekler.
    @Transactional
    public StokHareketiResponseDto create(StokHareketiRequestDto request) {
        validateRequest(request);
        StokHareketi hareket = fromRequest(request);
        hareket.setOlusturanUsername(resolveCurrentUsername());
        hareket.setOnayBekleniyor(Boolean.TRUE.equals(request.getOnayBekleniyor()));
        int delta = resolveDelta(request.getHareketTipi(), request.getMiktar());
        stokYonetimService.applyUrunStok(request.getUrunId(), delta);
        stokYonetimService.applyDepoStok(request.getDepoId(), request.getUrunId(), delta);
        StokHareketi saved = stokHareketiRepository.save(hareket);
        auditLogService.log("CREATE", "StokHareketi", saved.getId(), "Stok hareketi olusturuldu.");
        return toDto(saved);
    }

    // Eski hareketin stok etkisini geri alır, alanları günceller, yeni etkiyi uygular ve UPDATE audit yazar.
    @Transactional
    public StokHareketiResponseDto update(Long id, StokHareketiRequestDto request) {
        validateRequest(request);
        StokHareketi existing = getEntityById(id);
        int oldDelta = resolveDelta(existing.getHareketTipi(), existing.getMiktar());

        stokYonetimService.applyUrunStok(existing.getUrun().getId(), -oldDelta);
        stokYonetimService.applyDepoStok(
                existing.getDepo() == null ? null : existing.getDepo().getId(),
                existing.getUrun().getId(),
                -oldDelta
        );

        existing.setTarih(request.getTarih());
        existing.setMiktar(request.getMiktar());
        existing.setHareketTipi(normalizeType(request.getHareketTipi()));
        existing.setAciklama(request.getAciklama());
        existing.setUrun(resolveUrun(request.getUrunId()));
        existing.setDepo(resolveDepo(request.getDepoId()));
        existing.setTedarik(resolveTedarik(request.getTedarikId()));

        int newDelta = resolveDelta(existing.getHareketTipi(), existing.getMiktar());
        stokYonetimService.applyUrunStok(existing.getUrun().getId(), newDelta);
        stokYonetimService.applyDepoStok(
                existing.getDepo() == null ? null : existing.getDepo().getId(),
                existing.getUrun().getId(),
                newDelta
        );

        StokHareketi saved = stokHareketiRepository.save(existing);
        auditLogService.log("UPDATE", "StokHareketi", saved.getId(), "Stok hareketi guncellendi.");
        return toDto(saved);
    }

    // Hareketin stok etkisini geri alır, kaydı siler ve DELETE audit yazar.
    @Transactional
    public void delete(Long id) {
        StokHareketi existing = getEntityById(id);
        int delta = resolveDelta(existing.getHareketTipi(), existing.getMiktar());
        stokYonetimService.applyUrunStok(existing.getUrun().getId(), -delta);
        stokYonetimService.applyDepoStok(
                existing.getDepo() == null ? null : existing.getDepo().getId(),
                existing.getUrun().getId(),
                -delta
        );
        stokHareketiRepository.delete(existing);
        auditLogService.log("DELETE", "StokHareketi", id, "Stok hareketi silindi.");
    }

    // İstekte ürün, miktar ve hareket tipi zorunluluklarını kontrol eder.
    private void validateRequest(StokHareketiRequestDto request) {
        if (request.getUrunId() == null) {
            throw new IllegalArgumentException("Urun id zorunludur.");
        }
        if (request.getMiktar() == null || request.getMiktar() <= 0) {
            throw new IllegalArgumentException("Miktar 0'dan buyuk olmalidir.");
        }
        if (request.getHareketTipi() == null || request.getHareketTipi().isBlank()) {
            throw new IllegalArgumentException("Hareket tipi zorunludur.");
        }
    }

    // GIRIS için +miktar, CIKIS için -miktar döner; bilinmeyen tip için hata fırlatır.
    private int resolveDelta(String hareketTipi, Integer miktar) {
        String tip = normalizeType(hareketTipi);
        if ("GIRIS".equals(tip)) {
            return miktar;
        }
        if ("CIKIS".equals(tip)) {
            return -miktar;
        }
        throw new IllegalArgumentException("Gecersiz hareket tipi: " + hareketTipi);
    }

    // Türkçe karakterli giriş/çıkış yazımlarını dahili GIRIS/CIKIS sabitlerine normalize eder.
    private String normalizeType(String hareketTipi) {
        String value = hareketTipi.trim().toUpperCase();
        if ("GİRİS".equals(value)) {
            return "GIRIS";
        }
        if ("ÇIKIŞ".equals(value)) {
            return "CIKIS";
        }
        return value;
    }

    // Id ile StokHareketi entity döner; yoksa not found.
    private StokHareketi getEntityById(Long id) {
        return stokHareketiRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stok hareketi bulunamadi. id=" + id));
    }

    // DTO'dan yeni StokHareketi entity oluşturur (ilişkileri çözerek).
    private StokHareketi fromRequest(StokHareketiRequestDto request) {
        StokHareketi entity = new StokHareketi();
        entity.setTarih(request.getTarih());
        entity.setMiktar(request.getMiktar());
        entity.setHareketTipi(normalizeType(request.getHareketTipi()));
        entity.setAciklama(request.getAciklama());
        entity.setUrun(resolveUrun(request.getUrunId()));
        entity.setDepo(resolveDepo(request.getDepoId()));
        entity.setTedarik(resolveTedarik(request.getTedarikId()));
        return entity;
    }

    // Ürün id ile urun entity yükler.
    private urun resolveUrun(Long urunId) {
        return urunRepository.findById(urunId)
                .orElseThrow(() -> new ResourceNotFoundException("Urun bulunamadi. id=" + urunId));
    }

    // Depo id null ise null; doluysa depo entity yükler.
    private Depo resolveDepo(Long depoId) {
        if (depoId == null) {
            return null;
        }
        return depoRepository.findById(depoId)
                .orElseThrow(() -> new ResourceNotFoundException("Depo bulunamadi. id=" + depoId));
    }

    // Tedarik id null ise null; doluysa tedarik entity yükler.
    private Tedarik resolveTedarik(Long tedarikId) {
        if (tedarikId == null) {
            return null;
        }
        return tedarikRepository.findById(tedarikId)
                .orElseThrow(() -> new ResourceNotFoundException("Tedarik bulunamadi. id=" + tedarikId));
    }

    // StokHareketi entity alanlarını API cevabı DTO'suna kopyalar.
    private StokHareketiResponseDto toDto(StokHareketi entity) {
        StokHareketiResponseDto dto = new StokHareketiResponseDto();
        dto.setId(entity.getId());
        dto.setTarih(entity.getTarih());
        dto.setMiktar(entity.getMiktar());
        dto.setHareketTipi(entity.getHareketTipi());
        dto.setAciklama(entity.getAciklama());
        dto.setUrunId(entity.getUrun() == null ? null : entity.getUrun().getId());
        dto.setDepoId(entity.getDepo() == null ? null : entity.getDepo().getId());
        dto.setTedarikId(entity.getTedarik() == null ? null : entity.getTedarik().getId());
        dto.setOlusturanUsername(entity.getOlusturanUsername());
        dto.setOnayBekleniyor(entity.isOnayBekleniyor());
        return dto;
    }

    private static String resolveCurrentUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return null;
        }
        Object principal = auth.getPrincipal();
        if (principal == null || "anonymousUser".equals(principal)) {
            return null;
        }
        return auth.getName();
    }
}
