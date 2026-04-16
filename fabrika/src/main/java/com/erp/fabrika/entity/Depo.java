package com.erp.fabrika.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "depo")
public class Depo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String depoAdi;
    private String adres;

    // Getter & Setter
}

