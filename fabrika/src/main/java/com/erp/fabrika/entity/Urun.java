package com.erp.fabrika.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
@Entity
@Table(name = "urunler")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Urun {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ad", nullable = false, length = 120)
    private String ad;

    @Column(name = "fiyat", precision = 12, scale = 2)
    private BigDecimal fiyat;
}