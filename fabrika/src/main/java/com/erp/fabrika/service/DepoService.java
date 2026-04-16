package com.erp.fabrika.service;

import com.erp.fabrika.entity.Depo;
import com.erp.fabrika.repository.DepoRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class DepoService {

    private final DepoRepository depoRepository;

    public DepoService(DepoRepository depoRepository) {
        this.depoRepository = depoRepository;
    }

    public List<Depo> getAll() {
        return depoRepository.findAll();
    }

    public Depo getById(Long id) {
        return depoRepository.findById(id).orElse(null);
    }

    public Depo create(Depo depo) {
        return depoRepository.save(depo);
    }

    public Depo update(Long id, Depo depo) {
        return depoRepository.save(depo);
    }

    public void delete(Long id) {
        depoRepository.deleteById(id);
    }
}

