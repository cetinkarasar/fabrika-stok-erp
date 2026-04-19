package com.erp.fabrika.controller;

import com.erp.fabrika.entity.Depo;
import com.erp.fabrika.entity.DepoUrunStok;
import com.erp.fabrika.service.DepoService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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
@PreAuthorize("hasAnyRole('ADMIN','DEPO_SORUMLUSU')")
public class DepoController {

    private final DepoService depoService;

    // Depo iş kurallarını DepoService üzerinden sunar.
    public DepoController(DepoService depoService) {
        this.depoService = depoService;
    }

    // HTTP GET: tüm depoları JSON listesi olarak döner.
    @GetMapping
    public List<Depo> getAll() {
        return depoService.getAll();
    }

    // HTTP POST: istek gövdesindeki depoyu oluşturur ve kaydedilmiş halini döner.
    @PostMapping
    public Depo create(@RequestBody Depo depo) {
        return depoService.create(depo);
    }

    // HTTP GET /{id}: tek depo detayını döner.
    @GetMapping("/{id}")
    public ResponseEntity<Depo> getById(@PathVariable Long id) {
        return ResponseEntity.ok(depoService.getById(id));
    }

    // HTTP GET: verilen depodaki tüm ürün stok satırlarını listeler.
    @GetMapping("/{depoId}/urun-stoklari")
    public List<DepoUrunStok> listDepoUrunStoklari(@PathVariable Long depoId) {
        return depoService.listDepoUrunStoklari(depoId);
    }

    // HTTP GET: belirli depo ve ürün için tek stok satırını döner.
    @GetMapping("/{depoId}/urun-stoklari/{urunId}")
    public ResponseEntity<DepoUrunStok> getDepoUrunStoku(
            @PathVariable Long depoId,
            @PathVariable Long urunId
    ) {
        return ResponseEntity.ok(depoService.getDepoUrunStoku(depoId, urunId));
    }

    // HTTP PUT: id ile eşleşen depoyu gövde verisiyle günceller.
    @PutMapping("/{id}")
    public ResponseEntity<Depo> update(@PathVariable Long id, @RequestBody Depo depo) {
        return ResponseEntity.ok(depoService.update(id, depo));
    }

    // HTTP DELETE: depoyu siler; başarıda 204 No Content döner.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        depoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
