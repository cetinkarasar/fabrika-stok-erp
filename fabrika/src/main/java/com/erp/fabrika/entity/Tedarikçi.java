package com.erp.fabrika.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "tedarikci")
public class Tedarikçi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String tedarikciAdi;
    private String telefon;
    private String email;
    private String adres;

    // Getter & Setter
}

