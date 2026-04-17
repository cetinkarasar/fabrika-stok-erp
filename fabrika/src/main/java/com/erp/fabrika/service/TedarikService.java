package com.erp.fabrika.service;

import com.erp.fabrika.dto.TedarikRequestDto;
import com.erp.fabrika.dto.TedarikResponseDto;
import com.erp.fabrika.entity.Depo;
import com.erp.fabrika.entity.Tedarik;
import com.erp.fabrika.entity.Tedarikçi;
import com.erp.fabrika.entity.urun;
import com.erp.fabrika.exception.ResourceNotFoundException;
import com.erp.fabrika.repository.DepoRepository;
import com.erp.fabrika.repository.TedarikRepository;
import com.erp.fabrika.repository.TedarikçiRepository;
import com.erp.fabrika.repository.UrunRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.stream.Collectors;

@Service
public class TedarikService {

    private final TedarikRepository tedarikRepository;
    private final UrunRepository urunRepository;
    private final TedarikçiRepository tedarikciRepository;
    private final DepoRepository depoRepository;
    private final StokYonetimService stokYonetimService;
    private final AuditLogService auditLogService;

    public TedarikService(
            TedarikRepository tedarikRepository,
            UrunRepository urunRepository,
            TedarikçiRepository tedarikciRepository,
            DepoRepository depoRepository,
            StokYonetimService stokYonetimService,
            AuditLogService auditLogService
    ) {
        this.tedarikRepository = tedarikRepository;
        this.urunRepository = urunRepository;
        this.tedarikciRepository = tedarikciRepository;
        this.depoRepository = depoRepository;
        this.stokYonetimService = stokYonetimService;
        this.auditLogService = auditLogService;
    }

    public List<TedarikResponseDto> getAll() {
        return tedarikRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    public TedarikResponseDto getById(Long id) {
        return toDto(getEntityById(id));
    }

    @Transactional
    public TedarikResponseDto create(TedarikRequestDto request) {
        validateRequest(request);
        Tedarik tedarik = fromRequest(request);
        Tedarik saved = tedarikRepository.save(tedarik);
        stokYonetimService.applyUrunStok(saved.getUrun().getId(), saved.getMiktar());
        stokYonetimService.applyDepoStok(
                saved.getDepo() == null ? null : saved.getDepo().getId(),
                saved.getUrun().getId(),
                saved.getMiktar()
        );
        auditLogService.log("CREATE", "Tedarik", saved.getId(), "Tedarik olusturuldu.");
        return toDto(saved);
    }

    @Transactional
    public TedarikResponseDto update(Long id, TedarikRequestDto request) {
        validateRequest(request);
        Tedarik existing = getEntityById(id);

        stokYonetimService.applyUrunStok(existing.getUrun().getId(), -existing.getMiktar());
        stokYonetimService.applyDepoStok(
                existing.getDepo() == null ? null : existing.getDepo().getId(),
                existing.getUrun().getId(),
                -existing.getMiktar()
        );

        existing.setMiktar(request.getMiktar());
        existing.setBirimFiyat(request.getBirimFiyat());
        existing.setUrun(resolveUrun(request.getUrunId()));
        existing.setTedarikci(resolveTedarikci(request.getTedarikciId()));
        existing.setDepo(resolveDepo(request.getDepoId()));

        Tedarik saved = tedarikRepository.save(existing);
        stokYonetimService.applyUrunStok(saved.getUrun().getId(), saved.getMiktar());
        stokYonetimService.applyDepoStok(
                saved.getDepo() == null ? null : saved.getDepo().getId(),
                saved.getUrun().getId(),
                saved.getMiktar()
        );
        auditLogService.log("UPDATE", "Tedarik", saved.getId(), "Tedarik guncellendi.");
        return toDto(saved);
    }

    @Transactional
    public void delete(Long id) {
        Tedarik existing = getEntityById(id);
        stokYonetimService.applyUrunStok(existing.getUrun().getId(), -existing.getMiktar());
        stokYonetimService.applyDepoStok(
                existing.getDepo() == null ? null : existing.getDepo().getId(),
                existing.getUrun().getId(),
                -existing.getMiktar()
        );
        tedarikRepository.delete(existing);
        auditLogService.log("DELETE", "Tedarik", id, "Tedarik silindi.");
    }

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

    private Tedarik getEntityById(Long id) {
        return tedarikRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tedarik kaydi bulunamadi. id=" + id));
    }

    private Tedarik fromRequest(TedarikRequestDto request) {
        Tedarik tedarik = new Tedarik();
        tedarik.setMiktar(request.getMiktar());
        tedarik.setBirimFiyat(request.getBirimFiyat());
        tedarik.setUrun(resolveUrun(request.getUrunId()));
        tedarik.setTedarikci(resolveTedarikci(request.getTedarikciId()));
        tedarik.setDepo(resolveDepo(request.getDepoId()));
        return tedarik;
    }

    private urun resolveUrun(Long urunId) {
        return urunRepository.findById(urunId)
                .orElseThrow(() -> new ResourceNotFoundException("Urun bulunamadi. id=" + urunId));
    }

    private Tedarikçi resolveTedarikci(Long tedarikciId) {
        return tedarikciRepository.findById(tedarikciId)
                .orElseThrow(() -> new ResourceNotFoundException("Tedarikci bulunamadi. id=" + tedarikciId));
    }

    private Depo resolveDepo(Long depoId) {
        if (depoId == null) {
            return null;
        }
        return depoRepository.findById(depoId)
                .orElseThrow(() -> new ResourceNotFoundException("Depo bulunamadi. id=" + depoId));
    }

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

