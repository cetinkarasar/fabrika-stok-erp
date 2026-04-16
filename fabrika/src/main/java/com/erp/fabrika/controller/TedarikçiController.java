package com.erp.fabrika.controller;

import com.erp.fabrika.entity.Tedarikçi;
import com.erp.fabrika.repository.TedarikçiRepository;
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
    public Tedarikçi getById(@PathVariable Long id) {
        return tedarikçiRepository.findById(id).orElse(null);
    }

    @PutMapping("/{id}")
    public Tedarikçi update(@PathVariable Long id, @RequestBody Tedarikçi tedarikçi) {
        return tedarikçiRepository.save(tedarikçi);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        tedarikçiRepository.deleteById(id);
    }
}

