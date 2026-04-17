package com.erp.fabrika.entity;

import jakarta.persistence.*;

// Tedarik tablosunu temsil eder; ürün, tedarikçi, isteğe bağlı depo ve miktar/fiyat içerir.
@Entity
@Table(name = "tedarik")
public class Tedarik {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Integer miktar;
    private Double birimFiyat;

    @ManyToOne
    @JoinColumn(name = "urun_id")
    private urun urun;

    @ManyToOne
    @JoinColumn(name = "tedarikci_id")
    private Tedarikçi tedarikci;

    @ManyToOne
    @JoinColumn(name = "depo_id")
    private Depo depo;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getMiktar() {
        return miktar;
    }

    public void setMiktar(Integer miktar) {
        this.miktar = miktar;
    }

    public Double getBirimFiyat() {
        return birimFiyat;
    }

    public void setBirimFiyat(Double birimFiyat) {
        this.birimFiyat = birimFiyat;
    }

    public urun getUrun() {
        return urun;
    }

    public void setUrun(urun urun) {
        this.urun = urun;
    }

    public Tedarikçi getTedarikci() {
        return tedarikci;
    }

    public void setTedarikci(Tedarikçi tedarikci) {
        this.tedarikci = tedarikci;
    }

    public Depo getDepo() {
        return depo;
    }

    public void setDepo(Depo depo) {
        this.depo = depo;
    }
}

