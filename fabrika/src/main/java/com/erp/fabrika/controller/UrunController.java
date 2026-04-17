package com.erp.fabrika.controller;

import com.erp.fabrika.entity.urun;
import com.erp.fabrika.exception.ResourceNotFoundException;
import com.erp.fabrika.repository.UrunRepository;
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
    public ResponseEntity<urun> getById(@PathVariable Long id) {
        urun found = urunRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Urun bulunamadi. id=" + id));
        return ResponseEntity.ok(found);
    }

    @PutMapping("/{id}")
    public ResponseEntity<urun> update(@PathVariable Long id, @RequestBody urun urun) {
        urun existing = urunRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Urun bulunamadi. id=" + id));
        urun.setId(existing.getId());
        return ResponseEntity.ok(urunRepository.save(urun));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!urunRepository.existsById(id)) {
            throw new ResourceNotFoundException("Urun bulunamadi. id=" + id);
        }
        urunRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}

