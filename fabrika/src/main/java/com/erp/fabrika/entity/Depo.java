package com.erp.fabrika.entity;

import jakarta.persistence.*;

// Veritabanındaki depo tablosunu temsil eden JPA varlığı; depo adı, adres, kapasite ve sorumlu personeli saklar.
@Entity
@Table(name = "depo")
public class Depo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String depoAdi;
    private String adres;

    private Integer kapasite;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sorumlu_id")
    private Personel sorumlu;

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

    public Integer getKapasite() {
        return kapasite;
    }

    public void setKapasite(Integer kapasite) {
        this.kapasite = kapasite;
    }

    public Personel getSorumlu() {
        return sorumlu;
    }

    public void setSorumlu(Personel sorumlu) {
        this.sorumlu = sorumlu;
    }
}

