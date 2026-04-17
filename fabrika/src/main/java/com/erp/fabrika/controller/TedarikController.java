package com.erp.fabrika.controller;

import com.erp.fabrika.dto.TedarikRequestDto;
import com.erp.fabrika.dto.TedarikResponseDto;
import com.erp.fabrika.service.TedarikService;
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

    private final TedarikService tedarikService;

    public TedarikController(TedarikService tedarikService) {
        this.tedarikService = tedarikService;
    }

    @GetMapping
    public List<TedarikResponseDto> getAll() {
        return tedarikService.getAll();
    }

    @PostMapping
    public TedarikResponseDto create(@RequestBody TedarikRequestDto tedarik) {
        return tedarikService.create(tedarik);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TedarikResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(tedarikService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TedarikResponseDto> update(@PathVariable Long id, @RequestBody TedarikRequestDto tedarik) {
        return ResponseEntity.ok(tedarikService.update(id, tedarik));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        tedarikService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

