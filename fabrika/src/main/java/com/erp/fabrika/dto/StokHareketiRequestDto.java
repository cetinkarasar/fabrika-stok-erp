package com.erp.fabrika.dto;

import java.util.Date;

// Stok hareketi oluşturma/güncelleme isteğindeki tarih, miktar, tip ve ilişki id alanlarını taşır.
public class StokHareketiRequestDto {
    private Date tarih;
    private Integer miktar;
    private String hareketTipi;
    private String aciklama;
    private Long urunId;
    private Long depoId;
    private Long tedarikId;
    private Long personelId;

    /** true ise hareket onay bekliyor sayilir (varsayilan: false). */
    private Boolean onayBekleniyor;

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

    public Boolean getOnayBekleniyor() {
        return onayBekleniyor;
    }

    public void setOnayBekleniyor(Boolean onayBekleniyor) {
        this.onayBekleniyor = onayBekleniyor;
    }
}
