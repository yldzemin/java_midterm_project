package eticaret.servis;

import eticaret.istisnalar.GecersizGirisException;
import eticaret.model.ElektronikUrun;
import eticaret.model.GiyimUrunu;
import eticaret.model.KitapUrunu;
import eticaret.model.Admin;
import eticaret.model.Musteri;
import eticaret.model.Satici;

// Uygulama ilk kez açıldığında (veri dosyaları yokken) örnek kullanıcı ve ürünleri oluşturur.
// Giriş bilgileri:
//   Admin     : admin@eticaret.com / admin123
//   Satıcılar : tekno@eticaret.com, moda@eticaret.com, kitap@eticaret.com / 1234  (onaylı)
//               yeni@eticaret.com / 1234  (onay BEKLİYOR – admin panelini denemek için)
//   Müşteriler: ali@mail.com / 1234 (25000 TL),  ayse@mail.com / 1234 (3000 TL)
public class OrnekVeri {

    // KAVRAM: static metot – nesne oluşturmadan OrnekVeri.olustur(...) diye çağrılır.
    public static void olustur(EticaretSistemi sistem) {
        try {
            kullanicilariOlustur(sistem.getKullaniciYonetimi());
            urunleriOlustur(sistem);
        } catch (GecersizGirisException e) {
            // Boş sistemde email çakışması olamaz; yine de checked olduğu için yakalıyoruz.
            System.out.println("Örnek veri oluşturulamadı: " + e.getMessage());
        }
    }

    private static void kullanicilariOlustur(KullaniciYonetimi ky) throws GecersizGirisException {
        ky.tumKullanicilar().add(new Admin("Yönetici", "admin@eticaret.com", "admin123"));

        Satici tekno = ky.saticiKayitOl("Mehmet Yılmaz", "tekno@eticaret.com", "1234", "TeknoDünya");
        Satici moda = ky.saticiKayitOl("Zeynep Kaya", "moda@eticaret.com", "1234", "ModaButik");
        Satici kitap = ky.saticiKayitOl("Ahmet Demir", "kitap@eticaret.com", "1234", "KitapKurdu");
        ky.saticiKayitOl("Elif Şahin", "yeni@eticaret.com", "1234", "YeniMağaza");   // onaysız kalır
        ky.saticiOnayla(tekno);
        ky.saticiOnayla(moda);
        ky.saticiOnayla(kitap);

        Musteri ali = ky.musteriKayitOl("Ali Veli", "ali@mail.com", "1234");
        ali.bakiyeYukle(25000);
        Musteri ayse = ky.musteriKayitOl("Ayşe Çelik", "ayse@mail.com", "1234");
        ayse.bakiyeYukle(3000);
    }

    private static void urunleriOlustur(EticaretSistemi sistem) {
        KullaniciYonetimi ky = sistem.getKullaniciYonetimi();
        UrunYonetimi uy = sistem.getUrunYonetimi();
        // Satıcıları email ile bulup Satici'ya çeviriyoruz (kullaniciBul Kullanici döndürür).
        Satici tekno = (Satici) ky.kullaniciBul("tekno@eticaret.com");
        Satici moda = (Satici) ky.kullaniciBul("moda@eticaret.com");
        Satici kitap = (Satici) ky.kullaniciBul("kitap@eticaret.com");

        uy.urunEkle(new ElektronikUrun("Akıllı Telefon", 15000, 10, tekno, 24));
        uy.urunEkle(new ElektronikUrun("Dizüstü Bilgisayar", 32000, 5, tekno, 24));
        uy.urunEkle(new ElektronikUrun("Kablosuz Kulaklık", 1200, 25, tekno, 12));
        uy.urunEkle(new ElektronikUrun("Akıllı Saat", 4500, 8, tekno, 12));

        uy.urunEkle(new GiyimUrunu("Pamuklu Tişört", 250, 50, moda, "M"));
        uy.urunEkle(new GiyimUrunu("Kot Pantolon", 650, 30, moda, "L"));
        uy.urunEkle(new GiyimUrunu("Kışlık Mont", 2200, 12, moda, "XL"));

        uy.urunEkle(new KitapUrunu("Suç ve Ceza", 180, 20, kitap, "Dostoyevski"));
        uy.urunEkle(new KitapUrunu("Java ile Programlama", 420, 15, kitap, "Deitel"));
        uy.urunEkle(new KitapUrunu("Simyacı", 120, 3, kitap, "Paulo Coelho"));
    }
}
