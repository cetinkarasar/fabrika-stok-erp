package com.erp.fabrika.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "stoklar")
@Getter
@Setter
public class Stok {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "miktar", nullable = false)
    private int miktar;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "urun_id", nullable = false)
    private Urun urun;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "depo_id", nullable = false)
    private Depo depo;
}