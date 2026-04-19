package com.erp.fabrika.dto;

import java.util.Date;

// Stok hareketi cevabında entity yerine düz alanlar ve yabanci anahtar id'leri dönmek için kullanılır.
public class StokHareketiResponseDto {
    private Long id;
    private Date tarih;
    private Integer miktar;
    private String hareketTipi;
    private String aciklama;
    private Long urunId;
    private Long depoId;
    private Long tedarikId;
    private Long personelId;
    private String personelAdSoyad;
    private String olusturanUsername;
    private Boolean onayBekleniyor;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Date getTarih() {
        return tarih;
    }

    public void setTarih(Date tarih) {
        this.tarih = tarih;
    }

    public Integer getMiktar() {
        return miktar;
    }

    public void setMiktar(Integer miktar) {
        this.miktar = miktar;
    }

    public String getHareketTipi() {
        return hareketTipi;
    }

    public void setHareketTipi(String hareketTipi) {
        this.hareketTipi = hareketTipi;
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }

    public Long getUrunId() {
        return urunId;
    }

    public void setUrunId(Long urunId) {
        this.urunId = urunId;
    }

    public Long getDepoId() {
        return depoId;
    }

    public void setDepoId(Long depoId) {
        this.depoId = depoId;
    }

    public Long getTedarikId() {
        return tedarikId;
    }

    public void setTedarikId(Long tedarikId) {
        this.tedarikId = tedarikId;
    }

    public Long getPersonelId() {
        return personelId;
    }

    public void setPersonelId(Long personelId) {
        this.personelId = personelId;
    }

    public String getPersonelAdSoyad() {
        return personelAdSoyad;
    }

    public void setPersonelAdSoyad(String personelAdSoyad) {
        this.personelAdSoyad = personelAdSoyad;
    }

    public String getOlusturanUsername() {
        return olusturanUsername;
    }

    public void setOlusturanUsername(String olusturanUsername) {
        this.olusturanUsername = olusturanUsername;
    }

    public Boolean getOnayBekleniyor() {
        return onayBekleniyor;
    }

    public void setOnayBekleniyor(Boolean onayBekleniyor) {
        this.onayBekleniyor = onayBekleniyor;
    }
}
