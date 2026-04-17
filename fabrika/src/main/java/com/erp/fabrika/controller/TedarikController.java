package com.erp.fabrika.controller;

import com.erp.fabrika.entity.Tedarik;
import com.erp.fabrika.exception.ResourceNotFoundException;
import com.erp.fabrika.repository.TedarikRepository;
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
@RequestMapping("/tedarikler")
public class TedarikController {

    private final TedarikRepository tedarikRepository;

    public TedarikController(TedarikRepository tedarikRepository) {
        this.tedarikRepository = tedarikRepository;
    }

    @GetMapping
    public List<Tedarik> getAll() {
        return tedarikRepository.findAll();
    }

    @PostMapping
    public Tedarik create(@RequestBody Tedarik tedarik) {
        return tedarikRepository.save(tedarik);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Tedarik> getById(@PathVariable Long id) {
        Tedarik found = tedarikRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tedarik kaydi bulunamadi. id=" + id));
        return ResponseEntity.ok(found);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Tedarik> update(@PathVariable Long id, @RequestBody Tedarik tedarik) {
        Tedarik existing = tedarikRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tedarik kaydi bulunamadi. id=" + id));
        tedarik.setId(existing.getId());
        return ResponseEntity.ok(tedarikRepository.save(tedarik));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!tedarikRepository.existsById(id)) {
            throw new ResourceNotFoundException("Tedarik kaydi bulunamadi. id=" + id);
        }
        tedarikRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}

