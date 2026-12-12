package eticaret.servis;

import java.util.ArrayList;

import eticaret.istisnalar.GecersizGirisException;
import eticaret.istisnalar.SaticiOnaylanmamisException;
import eticaret.model.Kullanici;
import eticaret.model.Musteri;
import eticaret.model.Satici;

// Tüm kullanıcıları tutan ve kayıt/giriş/onay kurallarını uygulayan servis sınıfı.
public class KullaniciYonetimi {

    // KAVRAM: Polymorphism – tek listede Musteri, Satici ve Admin nesneleri birlikte durur.
    private ArrayList<Kullanici> kullanicilar;

    // Liste dosyadan okunmuş halde dışarıdan verilir (bkz. EticaretSistemi).
    public KullaniciYonetimi(ArrayList<Kullanici> kullanicilar) {
        this.kullanicilar = kullanicilar;
    }

    // ---------------- Kayıt ----------------

    public Musteri musteriKayitOl(String ad, String email, String sifre) throws GecersizGirisException {
        emailKullanimdaMi(email);
        Musteri yeni = new Musteri(ad, email, sifre);
        kullanicilar.add(yeni);
        return yeni;
    }

    // Yeni satıcı BEKLIYOR durumunda başlar; admin onaylayana kadar giriş yapamaz.
    public Satici saticiKayitOl(String ad, String email, String sifre, String magazaAdi)
            throws GecersizGirisException {
        emailKullanimdaMi(email);
        if (magazaAdi == null || magazaAdi.trim().isEmpty()) {
            throw new GecersizGirisException("Mağaza adı boş olamaz!");
        }
        Satici yeni = new Satici(ad, email, sifre, magazaAdi.trim());
        kullanicilar.add(yeni);
        return yeni;
    }

    // Aynı email ile ikinci kayıt yapılamaz.
    private void emailKullanimdaMi(String email) throws GecersizGirisException {
        if (kullaniciBul(email) != null) {
            throw new GecersizGirisException("Bu email zaten kayıtlı: " + email);
        }
    }

    // ---------------- Giriş ----------------

    // KAVRAM: throws ile birden fazla istisna – giriş iki farklı sebeple başarısız olabilir.
    public Kullanici girisYap(String email, String sifre)
            throws GecersizGirisException, SaticiOnaylanmamisException {
        Kullanici kullanici = kullaniciBul(email);
        if (kullanici == null) {
            throw new GecersizGirisException("Bu email ile kayıtlı kullanıcı yok!");
        }
        // Şifre yanlışsa girisKontrol() istisna fırlatır; burada yakalamıyoruz,
        // "throws" sayesinde istisna bu metodu çağırana (Controller'a) iletilir.
        kullanici.girisKontrol(sifre);

        // KAVRAM: instanceof + downcasting – sadece satıcılar için onay kontrolü yapılır.
        if (kullanici instanceof Satici) {
            Satici satici = (Satici) kullanici;
            satici.onayKontrol();
        }
        return kullanici;
    }

    // ---------------- Arama / listeleme ----------------

    public Kullanici kullaniciBul(String email) {
        if (email == null) {
            return null;
        }
        for (Kullanici k : kullanicilar) {
            if (k.getEmail().equalsIgnoreCase(email.trim())) {
                return k;
            }
        }
        return null;
    }

    public ArrayList<Kullanici> tumKullanicilar() {
        return kullanicilar;
    }

    // KAVRAM: instanceof + casting – Kullanici listesinden sadece satıcıları ayıklar.
    public ArrayList<Satici> saticilar() {
        ArrayList<Satici> sonuc = new ArrayList<Satici>();
        for (Kullanici k : kullanicilar) {
            if (k instanceof Satici) {
                sonuc.add((Satici) k);
            }
        }
        return sonuc;
    }

    public ArrayList<Musteri> musteriler() {
        ArrayList<Musteri> sonuc = new ArrayList<Musteri>();
        for (Kullanici k : kullanicilar) {
            if (k instanceof Musteri) {
                sonuc.add((Musteri) k);
            }
        }
        return sonuc;
    }

    public ArrayList<Satici> onayBekleyenSaticilar() {
        ArrayList<Satici> sonuc = new ArrayList<Satici>();
        for (Satici s : saticilar()) {
            if (s.getOnayDurumu().equals(Satici.BEKLIYOR)) {
                sonuc.add(s);
            }
        }
        return sonuc;
    }

    // ---------------- Admin işlemleri ----------------

    public void saticiOnayla(Satici satici) {
        satici.onayla();
    }

    public void saticiReddet(Satici satici) {
        satici.reddet();
    }
}
