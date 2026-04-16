package com.erp.fabrika.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "urun")
public class urun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String urunAdi;
    private String kategori;
    private String birim;
    private Integer minimumStok;
    private Double birimFiyat;

    // Getter & Setter
}

