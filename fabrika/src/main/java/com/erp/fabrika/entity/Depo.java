package com.erp.fabrika.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "depolar")
@Getter
@Setter
public class Depo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ad", nullable = false, length = 120)
    private String ad;

    @OneToMany(mappedBy = "depo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Stok> stoklar;
}