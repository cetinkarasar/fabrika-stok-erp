package com.erp.fabrika.controller;

import com.erp.fabrika.entity.urun;
import com.erp.fabrika.repository.UrunRepository;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/urunler")
public class UrunController {

    private final UrunRepository urunRepository;

    public UrunController(UrunRepository urunRepository) {
        this.urunRepository = urunRepository;
    }

    @GetMapping
    public List<urun> getAll() {
        return urunRepository.findAll();
    }

    @PostMapping
    public urun create(@RequestBody urun urun) {
        return urunRepository.save(urun);
    }

    @GetMapping("/{id}")
    public urun getById(@PathVariable Long id) {
        return urunRepository.findById(id).orElse(null);
    }

    @PutMapping("/{id}")
    public urun update(@PathVariable Long id, @RequestBody urun urun) {
        return urunRepository.save(urun);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        urunRepository.deleteById(id);
    }
}

