package com.erp.fabrika.service;

import com.erp.fabrika.entity.StokHareketi;
import com.erp.fabrika.repository.StokHareketiRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class StokHareketiService {

    private final StokHareketiRepository stokHareketiRepository;

    public StokHareketiService(StokHareketiRepository stokHareketiRepository) {
        this.stokHareketiRepository = stokHareketiRepository;
    }

    public List<StokHareketi> getAll() {
        return stokHareketiRepository.findAll();
    }

    public StokHareketi getById(Long id) {
        return stokHareketiRepository.findById(id).orElse(null);
    }

    public StokHareketi create(StokHareketi hareket) {
        return stokHareketiRepository.save(hareket);
    }

    public StokHareketi update(Long id, StokHareketi hareket) {
        return stokHareketiRepository.save(hareket);
    }

    public void delete(Long id) {
        stokHareketiRepository.deleteById(id);
    }
}

