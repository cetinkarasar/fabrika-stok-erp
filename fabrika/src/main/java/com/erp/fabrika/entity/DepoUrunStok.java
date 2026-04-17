package com.erp.fabrika.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

// Belirli bir depodaki belirli bir ürünün miktarını tutan ara tablo (depo_urun_stok) varlığıdır.
@Entity
@Table(
        name = "depo_urun_stok",
        uniqueConstraints = @UniqueConstraint(columnNames = {"depo_id", "urun_id"})
)
public class DepoUrunStok {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "depo_id", nullable = false)
    private Depo depo;

    @ManyToOne
    @JoinColumn(name = "urun_id", nullable = false)
    private urun urun;

    private Integer miktar;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Depo getDepo() {
        return depo;
    }

    public void setDepo(Depo depo) {
        this.depo = depo;
    }

    public urun getUrun() {
        return urun;
    }

    public void setUrun(urun urun) {
        this.urun = urun;
    }

    public Integer getMiktar() {
        return miktar;
    }

    public void setMiktar(Integer miktar) {
        this.miktar = miktar;
    }
}
