package com.erp.fabrika.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "stok_hareketleri")
@Getter
@Setter
public class StokHareketleri {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "miktar", nullable = false)
    private int miktar;

    @Column(name = "tip", nullable = false, length = 20)
    private String tip; // giris / cikis

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stok_id", nullable = false)
    private Stok stok;
}