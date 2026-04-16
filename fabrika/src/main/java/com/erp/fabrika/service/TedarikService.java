package com.erp.fabrika.service;

import com.erp.fabrika.entity.Tedarik;
import com.erp.fabrika.repository.TedarikRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TedarikService {

    private final TedarikRepository tedarikRepository;

    public TedarikService(TedarikRepository tedarikRepository) {
        this.tedarikRepository = tedarikRepository;
    }

    public List<Tedarik> getAll() {
        return tedarikRepository.findAll();
    }

    public Tedarik getById(Long id) {
        return tedarikRepository.findById(id).orElse(null);
    }

    public Tedarik create(Tedarik tedarik) {
        return tedarikRepository.save(tedarik);
    }

    public Tedarik update(Long id, Tedarik tedarik) {
        return tedarikRepository.save(tedarik);
    }

    public void delete(Long id) {
        tedarikRepository.deleteById(id);
    }
}

