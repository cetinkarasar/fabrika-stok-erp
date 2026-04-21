package com.erp.fabrika.entity;

import jakarta.persistence.*;

// Urun tablosunu temsil eder; stok, birim ve fiyat gibi katalog alanlarını içerir.
@Entity
@Table(name = "urun")
public class urun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String urunAdi;
    @Column(unique = true, length = 64)
    private String barkod;
    private String kategori;
    private String birim;
    private Integer mevcutStok;
    private Integer minimumStok;
    private Double birimFiyat;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUrunAdi() {
        return urunAdi;
    }

    public void setUrunAdi(String urunAdi) {
        this.urunAdi = urunAdi;
    }

    public String getBarkod() {
        return barkod;
    }

    public void setBarkod(String barkod) {
        this.barkod = barkod;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public String getBirim() {
        return birim;
    }

    public void setBirim(String birim) {
        this.birim = birim;
    }

    public Integer getMinimumStok() {
        return minimumStok;
    }

    public void setMinimumStok(Integer minimumStok) {
        this.minimumStok = minimumStok;
    }

    public Integer getMevcutStok() {
        return mevcutStok;
    }

    public void setMevcutStok(Integer mevcutStok) {
        this.mevcutStok = mevcutStok;
    }

    public Double getBirimFiyat() {
        return birimFiyat;
    }

    public void setBirimFiyat(Double birimFiyat) {
        this.birimFiyat = birimFiyat;
    }
}

