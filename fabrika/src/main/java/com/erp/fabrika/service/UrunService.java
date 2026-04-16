package com.erp.fabrika.service;

import com.erp.fabrika.entity.urun;
import com.erp.fabrika.repository.UrunRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class UrunService {

    private final UrunRepository urunRepository;

    public UrunService(UrunRepository urunRepository) {
        this.urunRepository = urunRepository;
    }

    public List<urun> getAll() {
        return urunRepository.findAll();
    }

    public urun getById(Long id) {
        return urunRepository.findById(id).orElse(null);
    }

    public urun create(urun urun) {
        return urunRepository.save(urun);
    }

    public urun update(Long id, urun urun) {
        return urunRepository.save(urun);
    }

    public void delete(Long id) {
        urunRepository.deleteById(id);
    }
}

