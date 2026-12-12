package eticaret.model;

import eticaret.arayuzler.Indirimli;

// KAVRAM: Kalıtım + Interface – GiyimUrunu da Indirimli'dir ama kuralı elektronikten farklıdır.
public class GiyimUrunu extends Urun implements Indirimli {

    public static final double KARGO_UCRETI = 30;
    public static final double MAKSIMUM_INDIRIM = 0.70;

    private String beden;

    public GiyimUrunu(String ad, double fiyat, int stok, Satici satici, String beden) {
        super(ad, fiyat, stok, satici);
        this.kategori = "Giyim";
        this.beden = beden;
    }

    // Dosyadan okurken kullanılır.
    public GiyimUrunu(int id, String ad, double fiyat, int stok, Satici satici, String beden) {
        super(id, ad, fiyat, stok, satici);
        this.kategori = "Giyim";
        this.beden = beden;
    }

    // KAVRAM: Polymorphism – giyimde kargo her zaman sabit 30 TL.
    @Override
    public double kargoUcretiHesapla() {
        return KARGO_UCRETI;
    }

    // Giyimde sezon sonu indirimleri büyük olabilir: en fazla %70.
    @Override
    public void indirimUygula(double oran) {
        if (oran <= 0 || oran > MAKSIMUM_INDIRIM) {
            throw new IllegalArgumentException("Giyimde indirim oranı 0 ile %70 arasında olmalı!");
        }
        double yeniFiyat = getFiyat() * (1 - oran);
        // Kuruşa yuvarlama: 839.9999 gibi değerler oluşmasın diye (Math.round en yakın tam sayıya yuvarlar).
        setFiyat(Math.round(yeniFiyat * 100) / 100.0);
    }

    public String getBeden() {
        return beden;
    }

    public void setBeden(String beden) {
        this.beden = beden;
    }

    @Override
    public String toString() {
        return super.toString() + " | Beden: " + beden;
    }

    @Override
    public String dosyaSatiriOlustur() {
        return super.dosyaSatiriOlustur() + AYIRAC + beden;
    }
}
