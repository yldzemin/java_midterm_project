package eticaret.model;

import java.util.ArrayList;

import eticaret.istisnalar.YetersizBakiyeException;

// KAVRAM: Kalıtım – Musteri, Kullanici'dan türer (extends). id, ad, email, sifre
// alanlarını ve metotlarını miras alır; üstüne bakiye, sepet ve siparişleri ekler.
public class Musteri extends Kullanici {

    private double bakiye;
    private Sepet sepet;
    private ArrayList<Siparis> siparisler;

    // KAVRAM: Constructor overloading + this(...) – bakiye verilmezse 0 ile başlar.
    // this(...) aynı sınıftaki diğer constructor'ı çağırır.
    public Musteri(String ad, String email, String sifre) {
        this(ad, email, sifre, 0);
    }

    public Musteri(String ad, String email, String sifre, double bakiye) {
        // KAVRAM: super(...) – üst sınıfın (Kullanici) constructor'ını çağırır. İlk satırda olmak zorunda.
        super(ad, email, sifre);
        this.bakiye = bakiye;
        this.sepet = new Sepet();
        this.siparisler = new ArrayList<Siparis>();
    }

    // Dosyadan okurken kullanılır (ID korunur).
    public Musteri(int id, String ad, String email, String sifre, double bakiye) {
        super(id, ad, email, sifre);
        this.bakiye = bakiye;
        this.sepet = new Sepet();
        this.siparisler = new ArrayList<Siparis>();
    }

    // KAVRAM: Overriding – soyut metodu (abstract) burada dolduruyoruz.
    @Override
    public String rolGetir() {
        return "MUSTERI";
    }

    public void bakiyeYukle(double miktar) {
        if (miktar <= 0) {
            throw new IllegalArgumentException("Yüklenecek miktar pozitif olmalı!");
        }
        bakiye = bakiye + miktar;
    }

    // KAVRAM: throws – bakiye yetmezse kendi checked istisnamızı fırlatıyoruz.
    public void bakiyedenDus(double tutar) throws YetersizBakiyeException {
        if (tutar > bakiye) {
            double eksik = tutar - bakiye;
            throw new YetersizBakiyeException(
                    String.format("Bakiye yetersiz! Gereken: %.2f TL, mevcut: %.2f TL", tutar, bakiye), eksik);
        }
        bakiye = bakiye - tutar;
    }

    public void siparisEkle(Siparis siparis) {
        siparisler.add(siparis);
    }

    public double getBakiye() {
        return bakiye;
    }

    public Sepet getSepet() {
        return sepet;
    }

    public ArrayList<Siparis> getSiparisler() {
        return siparisler;
    }

    // KAVRAM: Overriding + super.metot() – üst sınıfın toString()'ini kullanıp sonuna ekleme yapıyoruz.
    @Override
    public String toString() {
        return super.toString() + String.format(" | Bakiye: %.2f TL", bakiye);
    }

    // Dosya satırı: MUSTERI;id;ad;email;sifre;bakiye
    @Override
    public String dosyaSatiriOlustur() {
        return super.dosyaSatiriOlustur() + AYIRAC + bakiye;
    }
}
