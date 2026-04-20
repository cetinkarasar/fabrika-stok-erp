package com.erp.fabrika.service;

import com.erp.fabrika.entity.DepoSorumlusu;
import com.erp.fabrika.exception.ResourceNotFoundException;
import com.erp.fabrika.repository.DepoSorumlusuRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class DepoSorumlusuService {

    private final DepoSorumlusuRepository depoSorumlusuRepository;
    private final AuditLogService auditLogService;

    public DepoSorumlusuService(DepoSorumlusuRepository depoSorumlusuRepository, AuditLogService auditLogService) {
        this.depoSorumlusuRepository = depoSorumlusuRepository;
        this.auditLogService = auditLogService;
    }

    public List<DepoSorumlusu> getAll() {
        return depoSorumlusuRepository.findAll();
    }

    public DepoSorumlusu getById(Long id) {
        return depoSorumlusuRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Depo sorumlusu bulunamadi. id=" + id));
    }

    @Transactional
    public DepoSorumlusu create(DepoSorumlusu body) {
        validate(body, false);
        DepoSorumlusu entity = new DepoSorumlusu();
        entity.setIsim(body.getIsim().trim());
        entity.setNumara(StringUtils.hasText(body.getNumara()) ? body.getNumara().trim() : null);
        DepoSorumlusu saved = depoSorumlusuRepository.save(entity);
        auditLogService.log("CREATE", "DepoSorumlusu", saved.getId(), "Depo sorumlusu olusturuldu: " + saved.getIsim());
        return saved;
    }

    @Transactional
    public DepoSorumlusu update(Long id, DepoSorumlusu body) {
        DepoSorumlusu existing = getById(id);
        validate(body, true);
        existing.setIsim(body.getIsim().trim());
        existing.setNumara(StringUtils.hasText(body.getNumara()) ? body.getNumara().trim() : null);
        DepoSorumlusu saved = depoSorumlusuRepository.save(existing);
        auditLogService.log("UPDATE", "DepoSorumlusu", saved.getId(), "Depo sorumlusu guncellendi.");
        return saved;
    }

    @Transactional
    public void delete(Long id) {
        DepoSorumlusu existing = getById(id);
        depoSorumlusuRepository.delete(existing);
        auditLogService.log("DELETE", "DepoSorumlusu", id, "Depo sorumlusu silindi: " + existing.getIsim());
    }

    private void validate(DepoSorumlusu body, boolean update) {
        if (body == null) {
            throw new IllegalArgumentException("Depo sorumlusu bos olamaz.");
        }
        if (!StringUtils.hasText(body.getIsim())) {
            throw new IllegalArgumentException("Isim zorunludur.");
        }
        if (!update && body.getId() != null) {
            throw new IllegalArgumentException("Yeni kayitta id gonderilmemelidir.");
        }
    }
}
