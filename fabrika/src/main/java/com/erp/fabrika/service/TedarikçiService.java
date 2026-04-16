package com.erp.fabrika.service;

import com.erp.fabrika.entity.Tedarikçi;
import com.erp.fabrika.repository.TedarikçiRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TedarikçiService {

    private final TedarikçiRepository tedarikçiRepository;

    public TedarikçiService(TedarikçiRepository tedarikçiRepository) {
        this.tedarikçiRepository = tedarikçiRepository;
    }

    public List<Tedarikçi> getAll() {
        return tedarikçiRepository.findAll();
    }

    public Tedarikçi getById(Long id) {
        return tedarikçiRepository.findById(id).orElse(null);
    }

    public Tedarikçi create(Tedarikçi tedarikçi) {
        return tedarikçiRepository.save(tedarikçi);
    }

    public Tedarikçi update(Long id, Tedarikçi tedarikçi) {
        return tedarikçiRepository.save(tedarikçi);
    }

    public void delete(Long id) {
        tedarikçiRepository.deleteById(id);
    }
}
