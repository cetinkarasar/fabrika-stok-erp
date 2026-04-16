package com.erp.fabrika.entity;

import jakarta.persistence.*;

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

    // Getter & Setter
}

