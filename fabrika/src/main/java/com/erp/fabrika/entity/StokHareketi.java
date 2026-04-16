package com.erp.fabrika.entity;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "stok_hareketi")
public class StokHareketi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Date tarih;
    private Integer miktar;
    private String hareketTipi; // Giriş / Çıkış
    private String aciklama;

    @ManyToOne
    @JoinColumn(name = "urun_id")
    private urun urun;

    @ManyToOne
    @JoinColumn(name = "depo_id")
    private Depo depo;

    @ManyToOne
    @JoinColumn(name = "tedarik_id")
    private Tedarik tedarik;

    // Getter & Setter
}

