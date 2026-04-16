package com.erp.fabrika.controller;

import com.erp.fabrika.entity.StokHareketi;
import com.erp.fabrika.repository.StokHareketiRepository;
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
@RequestMapping("/stokhareketleri")
public class StokHareketiController {

    private final StokHareketiRepository stokHareketiRepository;

    public StokHareketiController(StokHareketiRepository stokHareketiRepository) {
        this.stokHareketiRepository = stokHareketiRepository;
    }

    @GetMapping
    public List<StokHareketi> getAll() {
        return stokHareketiRepository.findAll();
    }

    @PostMapping
    public StokHareketi create(@RequestBody StokHareketi hareket) {
        return stokHareketiRepository.save(hareket);
    }

    @GetMapping("/{id}")
    public StokHareketi getById(@PathVariable Long id) {
        return stokHareketiRepository.findById(id).orElse(null);
    }

    @PutMapping("/{id}")
    public StokHareketi update(@PathVariable Long id, @RequestBody StokHareketi hareket) {
        return stokHareketiRepository.save(hareket);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        stokHareketiRepository.deleteById(id);
    }
}

