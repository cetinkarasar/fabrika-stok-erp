package com.erp.fabrika.controller;

import com.erp.fabrika.entity.Tedarik;
import com.erp.fabrika.repository.TedarikRepository;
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
    public Tedarik getById(@PathVariable Long id) {
        return tedarikRepository.findById(id).orElse(null);
    }

    @PutMapping("/{id}")
    public Tedarik update(@PathVariable Long id, @RequestBody Tedarik tedarik) {
        return tedarikRepository.save(tedarik);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        tedarikRepository.deleteById(id);
    }
}

