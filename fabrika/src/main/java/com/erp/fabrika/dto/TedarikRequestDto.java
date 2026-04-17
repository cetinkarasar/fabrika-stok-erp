package com.erp.fabrika.dto;

// REST üzerinden yeni veya güncellenecek tedarik kaydı için gönderilen alanları taşır; alan erişimi getter/setter ile yapılır.
public class TedarikRequestDto {
    private Integer miktar;
    private Double birimFiyat;
    private Long urunId;
    private Long tedarikciId;
    private Long depoId;

    public Integer getMiktar() {
        return miktar;
    }

    public void setMiktar(Integer miktar) {
        this.miktar = miktar;
    }

    public Double getBirimFiyat() {
        return birimFiyat;
    }

    public void setBirimFiyat(Double birimFiyat) {
        this.birimFiyat = birimFiyat;
    }

    public Long getUrunId() {
        return urunId;
    }

    public void setUrunId(Long urunId) {
        this.urunId = urunId;
    }

    public Long getTedarikciId() {
        return tedarikciId;
    }

    public void setTedarikciId(Long tedarikciId) {
        this.tedarikciId = tedarikciId;
    }

    public Long getDepoId() {
        return depoId;
    }

    public void setDepoId(Long depoId) {
        this.depoId = depoId;
    }
}
