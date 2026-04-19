package com.erp.fabrika.service;

import com.erp.fabrika.dto.TedarikRequestDto;
import com.erp.fabrika.dto.TedarikResponseDto;
import com.erp.fabrika.entity.Depo;
import com.erp.fabrika.entity.StokHareketi;
import com.erp.fabrika.entity.Tedarik;
import com.erp.fabrika.entity.Tedarikçi;
import com.erp.fabrika.entity.urun;
import com.erp.fabrika.exception.ResourceNotFoundException;
import com.erp.fabrika.repository.DepoRepository;
import com.erp.fabrika.repository.StokHareketiRepository;
import com.erp.fabrika.repository.TedarikRepository;
import com.erp.fabrika.repository.TedarikçiRepository;
import com.erp.fabrika.repository.UrunRepository;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TedarikService {

    private final TedarikRepository tedarikRepository;
    private final UrunRepository urunRepository;
    private final TedarikçiRepository tedarikciRepository;
    private final DepoRepository depoRepository;
    private final StokYonetimService stokYonetimService;
    private final AuditLogService auditLogService;
    private final StokHareketiRepository stokHareketiRepository;

    // Tedarik ve ilişkili depolar ile stok/audit servislerini enjekte eder.
    public TedarikService(
            TedarikRepository tedarikRepository,
            UrunRepository urunRepository,
            TedarikçiRepository tedarikciRepository,
            DepoRepository depoRepository,
            StokYonetimService stokYonetimService,
            AuditLogService auditLogService,
            StokHareketiRepository stokHareketiRepository
    ) {
        this.tedarikRepository = tedarikRepository;
        this.urunRepository = urunRepository;
        this.tedarikciRepository = tedarikciRepository;
        this.depoRepository = depoRepository;
        this.stokYonetimService = stokYonetimService;
        this.auditLogService = auditLogService;
        this.stokHareketiRepository = stokHareketiRepository;
    }

    // Tüm tedarik kayıtlarını DTO listesine dönüştürerek döner.
    public List<TedarikResponseDto> getAll() {
        return tedarikRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    // Verilen depodaki tedarikleri listeler; depo yoksa not found, depoId null ise bad request.
    public List<TedarikResponseDto> getByDepoId(Long depoId) {
        if (depoId == null) {
            throw new IllegalArgumentException("depoId zorunludur.");
        }
        depoRepository.findById(depoId)
                .orElseThrow(() -> new ResourceNotFoundException("Depo bulunamadi. id=" + depoId));
        return tedarikRepository.findByDepo_Id(depoId).stream().map(this::toDto).collect(Collectors.toList());
    }

    // Verilen ürüne ait tedarikleri listeler; ürün yoksa not found, urunId null ise bad request.
    public List<TedarikResponseDto> getByUrunId(Long urunId) {
        if (urunId == null) {
            throw new IllegalArgumentException("urunId zorunludur.");
        }
        urunRepository.findById(urunId)
                .orElseThrow(() -> new ResourceNotFoundException("Urun bulunamadi. id=" + urunId));
        return tedarikRepository.findByUrun_Id(urunId).stream().map(this::toDto).collect(Collectors.toList());
    }

    // Hem depo hem ürün filtresiyle tedarikleri listeler; id'lerden biri null ise bad request.
    public List<TedarikResponseDto> getByDepoIdAndUrunId(Long depoId, Long urunId) {
        if (depoId == null || urunId == null) {
            throw new IllegalArgumentException("depoId ve urunId birlikte zorunludur.");
        }
        depoRepository.findById(depoId)
                .orElseThrow(() -> new ResourceNotFoundException("Depo bulunamadi. id=" + depoId));
        urunRepository.findById(urunId)
                .orElseThrow(() -> new ResourceNotFoundException("Urun bulunamadi. id=" + urunId));
        return tedarikRepository.findByDepo_IdAndUrun_Id(depoId, urunId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    // Tek tedarik kaydını DTO olarak döner.
    public TedarikResponseDto getById(Long id) {
        return toDto(getEntityById(id));
    }

    // Yeni tedarik oluşturur; ürün ve varsa depo stoklarını artırır ve CREATE audit yazar.
    @Transactional
    public TedarikResponseDto create(TedarikRequestDto request) {
        validateRequest(request);
        Tedarik tedarik = fromRequest(request);
        Tedarik saved = tedarikRepository.save(tedarik);
        Long depoId = saved.getDepo() == null ? null : saved.getDepo().getId();
        stokYonetimService.applyHareketKonumluDelta(depoId, saved.getUrun().getId(), saved.getMiktar());
        auditLogService.log("CREATE", "Tedarik", saved.getId(), "Tedarik olusturuldu.");
        kaydetTedarikHareketini(saved);
        return toDto(saved);
    }

    // Eski miktarın stok etkisini geri alır, alanları günceller, yeni miktarın etkisini uygular ve UPDATE audit yazar.
    @Transactional
    public TedarikResponseDto update(Long id, TedarikRequestDto request) {
        validateRequest(request);
        Tedarik existing = getEntityById(id);

        Long oldDepoId = existing.getDepo() == null ? null : existing.getDepo().getId();
        stokYonetimService.applyHareketKonumluDelta(oldDepoId, existing.getUrun().getId(), -existing.getMiktar());

        existing.setMiktar(request.getMiktar());
        existing.setBirimFiyat(request.getBirimFiyat());
        existing.setUrun(resolveUrun(request.getUrunId()));
        existing.setTedarikci(resolveTedarikci(request.getTedarikciId()));
        existing.setDepo(resolveDepo(request.getDepoId()));

        Tedarik saved = tedarikRepository.save(existing);
        Long newDepoId = saved.getDepo() == null ? null : saved.getDepo().getId();
        stokYonetimService.applyHareketKonumluDelta(newDepoId, saved.getUrun().getId(), saved.getMiktar());
        auditLogService.log("UPDATE", "Tedarik", saved.getId(), "Tedarik guncellendi.");
        syncTedarikHareketi(saved);
        return toDto(saved);
    }

    // Kaydın stok etkisini geri alır, siler ve DELETE audit yazar.
    @Transactional
    public void delete(Long id) {
        Tedarik existing = getEntityById(id);
        Long depoId = existing.getDepo() == null ? null : existing.getDepo().getId();
        stokYonetimService.applyHareketKonumluDelta(depoId, existing.getUrun().getId(), -existing.getMiktar());
        stokHareketiRepository.deleteAll(stokHareketiRepository.findByTedarik_Id(id));
        tedarikRepository.delete(existing);
        auditLogService.log("DELETE", "Tedarik", id, "Tedarik silindi.");
    }

    // Tedarik isteğinde miktar, fiyat ve zorunlu id alanlarını doğrular.
    private void validateRequest(TedarikRequestDto request) {
        if (request.getMiktar() == null || request.getMiktar() <= 0) {
            throw new IllegalArgumentException("Miktar 0'dan buyuk olmalidir.");
        }
        if (request.getBirimFiyat() == null || request.getBirimFiyat() < 0) {
            throw new IllegalArgumentException("Birim fiyat 0 veya daha buyuk olmalidir.");
        }
        if (request.getUrunId() == null || request.getTedarikciId() == null) {
            throw new IllegalArgumentException("Urun ve tedarikci zorunludur.");
        }
    }

    // Id ile Tedarik entity döner; yoksa ResourceNotFoundException fırlatır.
    private Tedarik getEntityById(Long id) {
        return tedarikRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tedarik kaydi bulunamadi. id=" + id));
    }

    // DTO'dan yeni Tedarik entity oluşturur (ilişkileri çözerek).
    private Tedarik fromRequest(TedarikRequestDto request) {
        Tedarik tedarik = new Tedarik();
        tedarik.setMiktar(request.getMiktar());
        tedarik.setBirimFiyat(request.getBirimFiyat());
        tedarik.setUrun(resolveUrun(request.getUrunId()));
        tedarik.setTedarikci(resolveTedarikci(request.getTedarikciId()));
        tedarik.setDepo(resolveDepo(request.getDepoId()));
        return tedarik;
    }

    // Ürün id ile urun entity yükler; yoksa not found.
    private urun resolveUrun(Long urunId) {
        return urunRepository.findById(urunId)
                .orElseThrow(() -> new ResourceNotFoundException("Urun bulunamadi. id=" + urunId));
    }

    // Tedarikçi id ile entity yükler; yoksa not found.
    private Tedarikçi resolveTedarikci(Long tedarikciId) {
        return tedarikciRepository.findById(tedarikciId)
                .orElseThrow(() -> new ResourceNotFoundException("Tedarikci bulunamadi. id=" + tedarikciId));
    }

    // Depo id null ise null; doluysa depo entity yükler, yoksa not found.
    private Depo resolveDepo(Long depoId) {
        if (depoId == null) {
            return null;
        }
        return depoRepository.findById(depoId)
                .orElseThrow(() -> new ResourceNotFoundException("Depo bulunamadi. id=" + depoId));
    }

    private void kaydetTedarikHareketini(Tedarik saved) {
        StokHareketi h = new StokHareketi();
        h.setTarih(new Date());
        h.setMiktar(saved.getMiktar());
        h.setHareketTipi("GIRIS");
        h.setAciklama("Tedarik girisi (otomatik)");
        h.setUrun(saved.getUrun());
        h.setDepo(saved.getDepo());
        h.setTedarik(saved);
        h.setPersonel(null);
        stokHareketiRepository.save(h);
    }

    private void syncTedarikHareketi(Tedarik saved) {
        List<StokHareketi> list = stokHareketiRepository.findByTedarik_Id(saved.getId());
        if (list.isEmpty()) {
            kaydetTedarikHareketini(saved);
            return;
        }
        for (int i = 1; i < list.size(); i++) {
            stokHareketiRepository.delete(list.get(i));
        }
        StokHareketi h = list.get(0);
        h.setTarih(new Date());
        h.setMiktar(saved.getMiktar());
        h.setUrun(saved.getUrun());
        h.setDepo(saved.getDepo());
        stokHareketiRepository.save(h);
    }

    // Tedarik entity alanlarını API cevabı DTO'suna kopyalar.
    private TedarikResponseDto toDto(Tedarik tedarik) {
        TedarikResponseDto dto = new TedarikResponseDto();
        dto.setId(tedarik.getId());
        dto.setMiktar(tedarik.getMiktar());
        dto.setBirimFiyat(tedarik.getBirimFiyat());
        dto.setUrunId(tedarik.getUrun() == null ? null : tedarik.getUrun().getId());
        dto.setTedarikciId(tedarik.getTedarikci() == null ? null : tedarik.getTedarikci().getId());
        dto.setDepoId(tedarik.getDepo() == null ? null : tedarik.getDepo().getId());
        return dto;
    }
}
