package com.erp.fabrika.entity;

import jakarta.persistence.*;
import java.util.Date;

// Stok giris/cikis hareketlerini kaydeden stok_hareketi tablosunun JPA karsiligidir.
@Entity
@Table(name = "stok_hareketi")
public class StokHareketi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Date tarih;
    private Integer miktar;
    private String hareketTipi; // Giriş / Çıkış
    private String aciklama;

    @ManyToOne
    @JoinColumn(name = "urun_id")
    private urun urun;

    @ManyToOne
    @JoinColumn(name = "depo_id")
    private Depo depo;

    @ManyToOne
    @JoinColumn(name = "tedarik_id")
    private Tedarik tedarik;

    @ManyToOne
    @JoinColumn(name = "personel_id")
    private Personel personel;

    /** JWT ile giris yapan kullanicinin kullanici adi; dashboard filtreleri icin. */
    @Column(name = "olusturan_username", length = 128)
    private String olusturanUsername;

    /** Onay bekleyen hareketler (gelecekte onay akisi ile guncellenir). */
    @Column(name = "onay_bekleniyor")
    private Boolean onayBekleniyor = Boolean.FALSE;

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

    public urun getUrun() {
        return urun;
    }

    public void setUrun(urun urun) {
        this.urun = urun;
    }

    public Depo getDepo() {
        return depo;
    }

    public void setDepo(Depo depo) {
        this.depo = depo;
    }

    public Tedarik getTedarik() {
        return tedarik;
    }

    public void setTedarik(Tedarik tedarik) {
        this.tedarik = tedarik;
    }

    public Personel getPersonel() {
        return personel;
    }

    public void setPersonel(Personel personel) {
        this.personel = personel;
    }

    public String getOlusturanUsername() {
        return olusturanUsername;
    }

    public void setOlusturanUsername(String olusturanUsername) {
        this.olusturanUsername = olusturanUsername;
    }

    public boolean isOnayBekleniyor() {
        return Boolean.TRUE.equals(onayBekleniyor);
    }

    public void setOnayBekleniyor(boolean onayBekleniyor) {
        this.onayBekleniyor = onayBekleniyor;
    }

    public Boolean getOnayBekleniyorRaw() {
        return onayBekleniyor;
    }
}
