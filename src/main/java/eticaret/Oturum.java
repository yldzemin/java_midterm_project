package eticaret;

import eticaret.model.Kullanici;

// Şu an giriş yapmış kullanıcıyı tutar. Ekranlar arasında geçerken "kim giriş yaptı?"
// bilgisini kaybetmemek için static alan kullanıyoruz.
public class Oturum {

    // KAVRAM: static – nesne oluşturmadan Oturum.getAktifKullanici() diye erişilir.
    private static Kullanici aktifKullanici;

    public static void girisYap(Kullanici kullanici) {
        aktifKullanici = kullanici;
    }

    public static void cikisYap() {
        aktifKullanici = null;
    }

    // Dönüş tipi Kullanici'dır; controller'lar ihtiyaçlarına göre (Musteri) veya (Satici) diye downcast eder.
    public static Kullanici getAktifKullanici() {
        return aktifKullanici;
    }
}
