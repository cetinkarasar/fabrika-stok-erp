package com.erp.fabrika.controller;

import com.erp.fabrika.entity.Tedarikçi;
import com.erp.fabrika.exception.ResourceNotFoundException;
import com.erp.fabrika.repository.TedarikçiRepository;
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
@RequestMapping("/tedarikciler")
public class TedarikçiController {

    private final TedarikçiRepository tedarikçiRepository;

    public TedarikçiController(TedarikçiRepository tedarikçiRepository) {
        this.tedarikçiRepository = tedarikçiRepository;
    }

    @GetMapping
    public List<Tedarikçi> getAll() {
        return tedarikçiRepository.findAll();
    }

    @PostMapping
    public Tedarikçi create(@RequestBody Tedarikçi tedarikçi) {
        return tedarikçiRepository.save(tedarikçi);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Tedarikçi> getById(@PathVariable Long id) {
        Tedarikçi found = tedarikçiRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tedarikci bulunamadi. id=" + id));
        return ResponseEntity.ok(found);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Tedarikçi> update(@PathVariable Long id, @RequestBody Tedarikçi tedarikçi) {
        Tedarikçi existing = tedarikçiRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tedarikci bulunamadi. id=" + id));
        tedarikçi.setId(existing.getId());
        return ResponseEntity.ok(tedarikçiRepository.save(tedarikçi));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!tedarikçiRepository.existsById(id)) {
            throw new ResourceNotFoundException("Tedarikci bulunamadi. id=" + id);
        }
        tedarikçiRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}

