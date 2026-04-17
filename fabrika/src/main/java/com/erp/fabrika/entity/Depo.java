package com.erp.fabrika.entity;

import jakarta.persistence.*;

// Veritabanındaki depo tablosunu temsil eden JPA varlığı; depo adı ve adres bilgisini saklar.
@Entity
@Table(name = "depo")
public class Depo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String depoAdi;
    private String adres;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDepoAdi() {
        return depoAdi;
    }

    public void setDepoAdi(String depoAdi) {
        this.depoAdi = depoAdi;
    }

    public String getAdres() {
        return adres;
    }

    public void setAdres(String adres) {
        this.adres = adres;
    }
}

