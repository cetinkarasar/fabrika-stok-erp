package com.erp.fabrika.controller;

import com.erp.fabrika.entity.Depo;
import com.erp.fabrika.exception.ResourceNotFoundException;
import com.erp.fabrika.repository.DepoRepository;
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
@RequestMapping("/depolar")
public class DepoController {

    private final DepoRepository depoRepository;

    public DepoController(DepoRepository depoRepository) {
        this.depoRepository = depoRepository;
    }

    @GetMapping
    public List<Depo> getAll() {
        return depoRepository.findAll();
    }

    @PostMapping
    public Depo create(@RequestBody Depo depo) {
        return depoRepository.save(depo);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Depo> getById(@PathVariable Long id) {
        Depo found = depoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Depo bulunamadi. id=" + id));
        return ResponseEntity.ok(found);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Depo> update(@PathVariable Long id, @RequestBody Depo depo) {
        Depo existing = depoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Depo bulunamadi. id=" + id));
        depo.setId(existing.getId());
        return ResponseEntity.ok(depoRepository.save(depo));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!depoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Depo bulunamadi. id=" + id);
        }
        depoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}

