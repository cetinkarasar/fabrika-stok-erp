package com.erp.fabrika.controller;

import com.erp.fabrika.entity.DepoSorumlusu;
import com.erp.fabrika.service.DepoSorumlusuService;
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
@RequestMapping({"/api/depo-sorumlulari", "/depo-sorumlulari"})
public class DepoSorumlusuController {

    private final DepoSorumlusuService depoSorumlusuService;

    public DepoSorumlusuController(DepoSorumlusuService depoSorumlusuService) {
        this.depoSorumlusuService = depoSorumlusuService;
    }

    @GetMapping
    public List<DepoSorumlusu> getAll() {
        return depoSorumlusuService.getAll();
    }

    @PostMapping
    public DepoSorumlusu create(@RequestBody DepoSorumlusu body) {
        return depoSorumlusuService.create(body);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DepoSorumlusu> getById(@PathVariable Long id) {
        return ResponseEntity.ok(depoSorumlusuService.getById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DepoSorumlusu> update(@PathVariable Long id, @RequestBody DepoSorumlusu body) {
        return ResponseEntity.ok(depoSorumlusuService.update(id, body));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        depoSorumlusuService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
