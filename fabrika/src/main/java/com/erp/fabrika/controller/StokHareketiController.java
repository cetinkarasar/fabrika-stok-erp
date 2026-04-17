package com.erp.fabrika.controller;

import com.erp.fabrika.entity.StokHareketi;
import com.erp.fabrika.exception.ResourceNotFoundException;
import com.erp.fabrika.repository.StokHareketiRepository;
import java.util.List;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<StokHareketi> getById(@PathVariable Long id) {
        StokHareketi found = stokHareketiRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stok hareketi bulunamadi. id=" + id));
        return ResponseEntity.ok(found);
    }

    @PutMapping("/{id}")
    public ResponseEntity<StokHareketi> update(@PathVariable Long id, @RequestBody StokHareketi hareket) {
        StokHareketi existing = stokHareketiRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Stok hareketi bulunamadi. id=" + id));
        hareket.setId(existing.getId());
        return ResponseEntity.ok(stokHareketiRepository.save(hareket));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!stokHareketiRepository.existsById(id)) {
            throw new ResourceNotFoundException("Stok hareketi bulunamadi. id=" + id);
        }
        stokHareketiRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}

