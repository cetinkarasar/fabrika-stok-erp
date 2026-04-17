package com.erp.fabrika.controller;

import com.erp.fabrika.entity.Tedarikçi;
import com.erp.fabrika.service.TedarikçiService;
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

    private final TedarikçiService tedarikçiService;

    // Tedarikçi CRUD işlemlerini TedarikçiService'e delege eder.
    public TedarikçiController(TedarikçiService tedarikçiService) {
        this.tedarikçiService = tedarikçiService;
    }

    // HTTP GET: tüm tedarikçileri listeler.
    @GetMapping
    public List<Tedarikçi> getAll() {
        return tedarikçiService.getAll();
    }

    // HTTP POST: yeni tedarikçi oluşturur.
    @PostMapping
    public Tedarikçi create(@RequestBody Tedarikçi tedarikçi) {
        return tedarikçiService.create(tedarikçi);
    }

    // HTTP GET /{id}: tek tedarikçi kaydını döner.
    @GetMapping("/{id}")
    public ResponseEntity<Tedarikçi> getById(@PathVariable Long id) {
        return ResponseEntity.ok(tedarikçiService.getById(id));
    }

    // HTTP PUT: tedarikçiyi günceller.
    @PutMapping("/{id}")
    public ResponseEntity<Tedarikçi> update(@PathVariable Long id, @RequestBody Tedarikçi tedarikçi) {
        return ResponseEntity.ok(tedarikçiService.update(id, tedarikçi));
    }

    // HTTP DELETE: tedarikçiyi siler; 204 No Content.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        tedarikçiService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
