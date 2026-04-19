package com.erp.fabrika.dto;

public class DepoUrunTasimaRequestDto {

    private Long urunId;
    private Integer miktar;

    public Long getUrunId() {
        return urunId;
    }

    public void setUrunId(Long urunId) {
        this.urunId = urunId;
    }

    public Integer getMiktar() {
        return miktar;
    }

    public void setMiktar(Integer miktar) {
        this.miktar = miktar;
    }
}
