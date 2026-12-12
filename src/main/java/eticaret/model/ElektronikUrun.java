package eticaret.model;

import eticaret.arayuzler.Indirimli;

// KAVRAM: extends + implements – ElektronikUrun hem Urun'dan türer hem Indirimli arayüzünü uygular.
public class ElektronikUrun extends Urun implements Indirimli {

    // KAVRAM: static final sabitler – bu sınıfa özel kurallar.
    public static final double KARGO_UCRETI = 50;
    public static final double UCRETSIZ_KARGO_SINIRI = 5000;
    public static final double MAKSIMUM_INDIRIM = 0.30;

    private int garantiSuresiAy;

    // KAVRAM: Constructor overloading + this(...) – garanti süresi verilmezse 24 ay kabul edilir.
    public ElektronikUrun(String ad, double fiyat, int stok, Satici satici) {
        this(ad, fiyat, stok, satici, 24);
    }

    public ElektronikUrun(String ad, double fiyat, int stok, Satici satici, int garantiSuresiAy) {
        super(ad, fiyat, stok, satici);
        // KAVRAM: protected – üst sınıftaki kategori alanına doğrudan erişiyoruz.
        this.kategori = "Elektronik";
        this.garantiSuresiAy = garantiSuresiAy;
    }

    // Dosyadan okurken kullanılır.
    public ElektronikUrun(int id, String ad, double fiyat, int stok, Satici satici, int garantiSuresiAy) {
        super(id, ad, fiyat, stok, satici);
        this.kategori = "Elektronik";
        this.garantiSuresiAy = garantiSuresiAy;
    }

    // KAVRAM: Polymorphism – elektronikte 5000 TL ve üstü kargo bedava, altı 50 TL.
    @Override
    public double kargoUcretiHesapla() {
        if (getFiyat() >= UCRETSIZ_KARGO_SINIRI) {
            return 0;
        }
        return KARGO_UCRETI;
    }

    // KAVRAM: Interface metodunu uygulama – elektronikte en fazla %30 indirim yapılabilir.
    @Override
    public void indirimUygula(double oran) {
        if (oran <= 0 || oran > MAKSIMUM_INDIRIM) {
            throw new IllegalArgumentException("Elektronikte indirim oranı 0 ile %30 arasında olmalı!");
        }
        double yeniFiyat = getFiyat() * (1 - oran);
        // Kuruşa yuvarlama: 839.9999 gibi değerler oluşmasın diye (Math.round en yakın tam sayıya yuvarlar).
        setFiyat(Math.round(yeniFiyat * 100) / 100.0);
    }

    public int getGarantiSuresiAy() {
        return garantiSuresiAy;
    }

    public void setGarantiSuresiAy(int garantiSuresiAy) {
        this.garantiSuresiAy = garantiSuresiAy;
    }

    // KAVRAM: Overriding + super.toString()
    @Override
    public String toString() {
        return super.toString() + " | Garanti: " + garantiSuresiAy + " ay";
    }

    @Override
    public String dosyaSatiriOlustur() {
        return super.dosyaSatiriOlustur() + AYIRAC + garantiSuresiAy;
    }
}
