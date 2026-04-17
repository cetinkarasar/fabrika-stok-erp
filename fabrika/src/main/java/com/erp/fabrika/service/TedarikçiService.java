package com.erp.fabrika.service;

import com.erp.fabrika.entity.Tedarikçi;
import com.erp.fabrika.exception.ResourceNotFoundException;
import com.erp.fabrika.repository.TedarikçiRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class TedarikçiService {

    private final TedarikçiRepository tedarikçiRepository;
    private final AuditLogService auditLogService;

    // Tedarikçi deposu ve audit servisini enjekte eder.
    public TedarikçiService(TedarikçiRepository tedarikçiRepository, AuditLogService auditLogService) {
        this.tedarikçiRepository = tedarikçiRepository;
        this.auditLogService = auditLogService;
    }

    // Tüm tedarikçi kayıtlarını listeler.
    public List<Tedarikçi> getAll() {
        return tedarikçiRepository.findAll();
    }

    // Id ile tedarikçi döner; yoksa ResourceNotFoundException fırlatır.
    public Tedarikçi getById(Long id) {
        return tedarikçiRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tedarikci bulunamadi. id=" + id));
    }

    // Doğrulama sonrası tedarikçiyi kaydeder ve CREATE audit yazar.
    @Transactional
    public Tedarikçi create(Tedarikçi tedarikçi) {
        validateTedarikci(tedarikçi, false);
        Tedarikçi saved = tedarikçiRepository.save(tedarikçi);
        auditLogService.log("CREATE", "Tedarikci", saved.getId(), "Tedarikci olusturuldu: " + saved.getTedarikciAdi());
        return saved;
    }

    // Mevcut kaydı bulur, iletişim ve adres alanlarını günceller, kaydeder ve UPDATE audit yazar.
    @Transactional
    public Tedarikçi update(Long id, Tedarikçi tedarikçi) {
        Tedarikçi existing = getById(id);
        validateTedarikci(tedarikçi, true);
        existing.setTedarikciAdi(tedarikçi.getTedarikciAdi());
        existing.setTelefon(tedarikçi.getTelefon());
        existing.setEmail(tedarikçi.getEmail());
        existing.setAdres(tedarikçi.getAdres());
        Tedarikçi saved = tedarikçiRepository.save(existing);
        auditLogService.log("UPDATE", "Tedarikci", saved.getId(), "Tedarikci guncellendi.");
        return saved;
    }

    // Tedarikçiyi siler ve DELETE audit yazar.
    @Transactional
    public void delete(Long id) {
        Tedarikçi existing = getById(id);
        tedarikçiRepository.delete(existing);
        auditLogService.log("DELETE", "Tedarikci", id, "Tedarikci silindi: " + existing.getTedarikciAdi());
    }

    // Tedarikçi adı ve yeni kayıtta id gönderilmemesi kurallarını doğrular.
    private void validateTedarikci(Tedarikçi tedarikçi, boolean update) {
        if (tedarikçi == null) {
            throw new IllegalArgumentException("Tedarikci bos olamaz.");
        }
        if (!StringUtils.hasText(tedarikçi.getTedarikciAdi())) {
            throw new IllegalArgumentException("Tedarikci adi zorunludur.");
        }
        if (!update && tedarikçi.getId() != null) {
            throw new IllegalArgumentException("Yeni tedarikci kaydinda id gonderilmemelidir.");
        }
    }
}
