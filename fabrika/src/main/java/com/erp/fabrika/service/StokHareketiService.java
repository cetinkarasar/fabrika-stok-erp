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

    public List<StokHareketiResponseDto> getAll() {
        return stokHareketiRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    public StokHareketiResponseDto getById(Long id) {
        return toDto(getEntityById(id));
    }

    @Transactional
    public StokHareketiResponseDto create(StokHareketiRequestDto request) {
        validateRequest(request);
        StokHareketi hareket = fromRequest(request);
        int delta = resolveDelta(request.getHareketTipi(), request.getMiktar());
        stokYonetimService.applyUrunStok(request.getUrunId(), delta);
        stokYonetimService.applyDepoStok(request.getDepoId(), request.getUrunId(), delta);
        StokHareketi saved = stokHareketiRepository.save(hareket);
        auditLogService.log("CREATE", "StokHareketi", saved.getId(), "Stok hareketi olusturuldu.");
        return toDto(saved);
    }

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

    private StokHareketi getEntityById(Long id) {
        return stokHareketiRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stok hareketi bulunamadi. id=" + id));
    }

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

    private urun resolveUrun(Long urunId) {
        return urunRepository.findById(urunId)
                .orElseThrow(() -> new ResourceNotFoundException("Urun bulunamadi. id=" + urunId));
    }

    private Depo resolveDepo(Long depoId) {
        if (depoId == null) {
            return null;
        }
        return depoRepository.findById(depoId)
                .orElseThrow(() -> new ResourceNotFoundException("Depo bulunamadi. id=" + depoId));
    }

    private Tedarik resolveTedarik(Long tedarikId) {
        if (tedarikId == null) {
            return null;
        }
        return tedarikRepository.findById(tedarikId)
                .orElseThrow(() -> new ResourceNotFoundException("Tedarik bulunamadi. id=" + tedarikId));
    }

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
        return dto;
    }
}

