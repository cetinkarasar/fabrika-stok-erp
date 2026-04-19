package com.erp.fabrika.dto;

public class DepoRequestDto {

    private String depoAdi;
    private String adres;
    private Integer kapasite;
    private Long sorumluId;
    /** Ana depo işaretlemesi; null veya false = yan depo. */
    private Boolean anaDepo;

    public String getDepoAdi() {
        return depoAdi;
    }

    public void setDepoAdi(String depoAdi) {
        this.depoAdi = depoAdi;
    }

    public String getAdres() {
        return adres;
    }

    public void setAdres(String adres) {
        this.adres = adres;
    }

    public Integer getKapasite() {
        return kapasite;
    }

    public void setKapasite(Integer kapasite) {
        this.kapasite = kapasite;
    }

    public Long getSorumluId() {
        return sorumluId;
    }

    public void setSorumluId(Long sorumluId) {
        this.sorumluId = sorumluId;
    }

    public Boolean getAnaDepo() {
        return anaDepo;
    }

    public void setAnaDepo(Boolean anaDepo) {
        this.anaDepo = anaDepo;
    }
}
