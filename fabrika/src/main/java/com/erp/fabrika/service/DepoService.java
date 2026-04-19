package com.erp.fabrika.service;

import com.erp.fabrika.dto.DepoRequestDto;
import com.erp.fabrika.dto.DepoResponseDto;
import com.erp.fabrika.dto.WarehouseOptionDto;
import com.erp.fabrika.entity.Depo;
import com.erp.fabrika.entity.DepoUrunStok;
import com.erp.fabrika.entity.Personel;
import com.erp.fabrika.exception.ResourceNotFoundException;
import com.erp.fabrika.repository.DepoRepository;
import com.erp.fabrika.repository.DepoUrunStokRepository;
import com.erp.fabrika.repository.PersonelRepository;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class DepoService {

    private final DepoRepository depoRepository;
    private final DepoUrunStokRepository depoUrunStokRepository;
    private final PersonelRepository personelRepository;
    private final AuditLogService auditLogService;

    public DepoService(
            DepoRepository depoRepository,
            DepoUrunStokRepository depoUrunStokRepository,
            PersonelRepository personelRepository,
            AuditLogService auditLogService
    ) {
        this.depoRepository = depoRepository;
        this.depoUrunStokRepository = depoUrunStokRepository;
        this.personelRepository = personelRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional(readOnly = true)
    public List<DepoResponseDto> getAllAsDto() {
        return depoRepository.findAllWithSorumlu().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<WarehouseOptionDto> listWarehouseOptions() {
        return depoRepository.findAll(Sort.by(Sort.Order.asc("depoAdi"))).stream()
                .map(d -> {
                    WarehouseOptionDto dto = new WarehouseOptionDto();
                    dto.setId(d.getId());
                    dto.setName(d.getDepoAdi());
                    dto.setAnaDepo(d.getAnaDepo() != null && d.getAnaDepo());
                    dto.setKapasite(d.getKapasite());
                    long sum = depoUrunStokRepository.sumMiktarByDepo_Id(d.getId());
                    int dol = (int) Math.min(Integer.MAX_VALUE, sum);
                    dto.setMevcutDoluluk(dol);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public DepoResponseDto getByIdAsDto(Long id) {
        Depo depo = depoRepository.findByIdWithSorumlu(id)
                .orElseThrow(() -> new ResourceNotFoundException("Depo bulunamadi. id=" + id));
        return toDto(depo);
    }

    @Transactional
    public DepoResponseDto create(DepoRequestDto request) {
        validateDepoRequest(request);
        Depo depo = new Depo();
        depo.setDepoAdi(request.getDepoAdi().trim());
        depo.setAdres(StringUtils.hasText(request.getAdres()) ? request.getAdres().trim() : null);
        depo.setKapasite(request.getKapasite());
        depo.setAnaDepo(Boolean.TRUE.equals(request.getAnaDepo()));
        depo.setSorumlu(resolvePersonel(request.getSorumluId()));
        Depo saved = depoRepository.save(depo);
        auditLogService.log("CREATE", "Depo", saved.getId(), "Depo olusturuldu: " + saved.getDepoAdi());
        return toDto(saved);
    }

    @Transactional
    public DepoResponseDto update(Long id, DepoRequestDto request) {
        Depo existing = depoRepository.findByIdWithSorumlu(id)
                .orElseThrow(() -> new ResourceNotFoundException("Depo bulunamadi. id=" + id));
        validateDepoRequest(request);
        existing.setDepoAdi(request.getDepoAdi().trim());
        existing.setAdres(StringUtils.hasText(request.getAdres()) ? request.getAdres().trim() : null);
        existing.setKapasite(request.getKapasite());
        existing.setAnaDepo(Boolean.TRUE.equals(request.getAnaDepo()));
        existing.setSorumlu(resolvePersonel(request.getSorumluId()));
        Depo saved = depoRepository.save(existing);
        auditLogService.log("UPDATE", "Depo", saved.getId(), "Depo guncellendi.");
        return toDto(saved);
    }

    @Transactional
    public void delete(Long id) {
        Depo existing = depoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Depo bulunamadi. id=" + id));
        long stokSatirlari = depoUrunStokRepository.countByDepo_Id(id);
        if (stokSatirlari > 0) {
            throw new IllegalArgumentException(
                    "Depoda urun stok satirlari bulunuyor. Once stoklari tasiyin veya sifirlayin. depoId=" + id
            );
        }
        depoRepository.delete(existing);
        auditLogService.log("DELETE", "Depo", id, "Depo silindi: " + existing.getDepoAdi());
    }

    public List<DepoUrunStok> listDepoUrunStoklari(Long depoId) {
        depoRepository.findById(depoId)
                .orElseThrow(() -> new ResourceNotFoundException("Depo bulunamadi. id=" + depoId));
        return depoUrunStokRepository.findByDepo_IdOrderByUrun_Id(depoId);
    }

    public DepoUrunStok getDepoUrunStoku(Long depoId, Long urunId) {
        depoRepository.findById(depoId)
                .orElseThrow(() -> new ResourceNotFoundException("Depo bulunamadi. id=" + depoId));
        return depoUrunStokRepository.findByDepoIdAndUrunId(depoId, urunId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Depo urun stoku bulunamadi. depoId=" + depoId + ", urunId=" + urunId
                ));
    }

    private Personel resolvePersonel(Long sorumluId) {
        if (sorumluId == null) {
            throw new IllegalArgumentException("Depo sorumlusu secilmelidir.");
        }
        return personelRepository.findById(sorumluId)
                .orElseThrow(() -> new IllegalArgumentException("Personel bulunamadi. id=" + sorumluId));
    }

    private void validateDepoRequest(DepoRequestDto request) {
        if (request == null) {
            throw new IllegalArgumentException("Depo bos olamaz.");
        }
        if (!StringUtils.hasText(request.getDepoAdi())) {
            throw new IllegalArgumentException("Depo adi zorunludur.");
        }
        if (request.getSorumluId() == null) {
            throw new IllegalArgumentException("Depo sorumlusu secilmelidir.");
        }
        if (request.getKapasite() != null && request.getKapasite() < 0) {
            throw new IllegalArgumentException("Kapasite negatif olamaz.");
        }
    }

    private DepoResponseDto toDto(Depo d) {
        long mevcut = depoUrunStokRepository.sumMiktarByDepo_Id(d.getId());
        int mevcutInt = (int) Math.min(Integer.MAX_VALUE, mevcut);
        DepoResponseDto dto = new DepoResponseDto();
        dto.setId(d.getId());
        dto.setDepoAdi(d.getDepoAdi());
        dto.setAdres(d.getAdres());
        dto.setKapasite(d.getKapasite());
        dto.setMevcutDoluluk(mevcutInt);
        dto.setDolulukYuzdesi(hesaplaYuzde(d.getKapasite(), mevcutInt));
        dto.setAnaDepo(d.getAnaDepo() != null && d.getAnaDepo());
        if (d.getSorumlu() != null) {
            dto.setSorumluId(d.getSorumlu().getId());
            dto.setSorumluAdSoyad(d.getSorumlu().getAdSoyad());
        }
        return dto;
    }

    private static Integer hesaplaYuzde(Integer kapasite, int mevcut) {
        if (kapasite == null || kapasite <= 0) {
            return null;
        }
        return (int) Math.min(100, Math.round(100.0 * mevcut / kapasite));
    }
}
