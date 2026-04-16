package com.erp.fabrika.controller;

import com.erp.fabrika.entity.Depo;
import com.erp.fabrika.repository.DepoRepository;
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
    public Depo getById(@PathVariable Long id) {
        return depoRepository.findById(id).orElse(null);
    }

    @PutMapping("/{id}")
    public Depo update(@PathVariable Long id, @RequestBody Depo depo) {
        return depoRepository.save(depo);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        depoRepository.deleteById(id);
    }
}

