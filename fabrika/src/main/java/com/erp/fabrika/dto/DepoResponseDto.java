package com.erp.fabrika.dto;

public class DepoResponseDto {

    private Long id;
    private String depoAdi;
    private String adres;
    private Integer kapasite;
    private int mevcutDoluluk;
    private Integer dolulukYuzdesi;
    private Long sorumluId;
    private String sorumluAdSoyad;
    private boolean anaDepo;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public int getMevcutDoluluk() {
        return mevcutDoluluk;
    }

    public void setMevcutDoluluk(int mevcutDoluluk) {
        this.mevcutDoluluk = mevcutDoluluk;
    }

    public Integer getDolulukYuzdesi() {
        return dolulukYuzdesi;
    }

    public void setDolulukYuzdesi(Integer dolulukYuzdesi) {
        this.dolulukYuzdesi = dolulukYuzdesi;
    }

    public Long getSorumluId() {
        return sorumluId;
    }

    public void setSorumluId(Long sorumluId) {
        this.sorumluId = sorumluId;
    }

    public String getSorumluAdSoyad() {
        return sorumluAdSoyad;
    }

    public void setSorumluAdSoyad(String sorumluAdSoyad) {
        this.sorumluAdSoyad = sorumluAdSoyad;
    }

    public boolean isAnaDepo() {
        return anaDepo;
    }

    public void setAnaDepo(boolean anaDepo) {
        this.anaDepo = anaDepo;
    }
}
