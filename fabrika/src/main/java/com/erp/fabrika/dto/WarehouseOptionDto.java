package com.erp.fabrika.dto;

public class WarehouseOptionDto {

    private Long id;
    private String name;
    private Boolean anaDepo;
    private Integer kapasite;
    private Integer mevcutDoluluk;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Boolean getAnaDepo() {
        return anaDepo;
    }

    public void setAnaDepo(Boolean anaDepo) {
        this.anaDepo = anaDepo;
    }

    public Integer getKapasite() {
        return kapasite;
    }

    public void setKapasite(Integer kapasite) {
        this.kapasite = kapasite;
    }

    public Integer getMevcutDoluluk() {
        return mevcutDoluluk;
    }

    public void setMevcutDoluluk(Integer mevcutDoluluk) {
        this.mevcutDoluluk = mevcutDoluluk;
    }
}
