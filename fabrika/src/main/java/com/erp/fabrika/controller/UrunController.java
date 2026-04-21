package com.erp.fabrika.controller;

import com.erp.fabrika.entity.urun;
import com.erp.fabrika.service.QRCodeService;
import com.erp.fabrika.service.UrunService;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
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
@RequestMapping({"/urunler", "/api/urunler"})
public class UrunController {

    private final UrunService urunService;
    private final QRCodeService qrCodeService;

    // Ürün işlemlerini UrunService ile yönlendirir.
    public UrunController(UrunService urunService, QRCodeService qrCodeService) {
        this.urunService = urunService;
        this.qrCodeService = qrCodeService;
    }

    // HTTP GET: tüm ürünleri listeler.
    @GetMapping
    public List<urun> getAll() {
        return urunService.getAll();
    }

    // HTTP GET: minimum stok eşiğinin altındaki ürünleri listeler.
    @GetMapping("/dusuk-stok")
    public List<urun> getDusukStokUrunleri() {
        return urunService.getDusukStokUrunleri();
    }

    // HTTP POST: yeni ürün oluşturur.
    @PostMapping
    public urun create(@RequestBody urun urun) {
        return urunService.create(urun);
    }

    // HTTP GET /{id}: tek ürün detayını döner.
    @GetMapping("/{id}")
    public ResponseEntity<urun> getById(@PathVariable Long id) {
        return ResponseEntity.ok(urunService.getById(id));
    }

    @GetMapping(value = "/{id}/qrcode", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> getProductQrCode(@PathVariable Long id) {
        String barcode = urunService.getOrCreateBarcode(id);
        byte[] png = qrCodeService.generatePng(barcode, 250, 250);
        return ResponseEntity.ok()
                .header(HttpHeaders.CACHE_CONTROL, "no-store")
                .contentType(MediaType.IMAGE_PNG)
                .body(png);
    }

    // HTTP PUT: ürünü günceller.
    @PutMapping("/{id}")
    public ResponseEntity<urun> update(@PathVariable Long id, @RequestBody urun urun) {
        return ResponseEntity.ok(urunService.update(id, urun));
    }

    // HTTP DELETE: ürünü siler; 204 No Content.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        urunService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
