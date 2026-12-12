package eticaret;

import java.io.File;
import java.util.ArrayList;
import java.util.Scanner;

import eticaret.istisnalar.GecersizGirisException;
import eticaret.istisnalar.SaticiOnaylanmamisException;
import eticaret.istisnalar.StokYetersizException;
import eticaret.istisnalar.YetersizBakiyeException;
import eticaret.model.Kullanici;
import eticaret.model.Musteri;
import eticaret.model.Satici;
import eticaret.model.Siparis;
import eticaret.model.Urun;
import eticaret.servis.EticaretSistemi;
import eticaret.servis.KullaniciYonetimi;
import eticaret.servis.SiparisYonetimi;
import eticaret.servis.UrunYonetimi;

// Aşama 2 konsol testi: servis sınıfları + dosyaya kaydet/oku.
// Gerçek "veriler" klasörünü bozmamak için "test_veriler" klasörünü kullanır ve her çalışmada sıfırlar.
public class ServisTest {

    static final String TEST_KLASORU = "test_veriler";

    static EticaretSistemi sistem;
    static KullaniciYonetimi ky;
    static UrunYonetimi uy;
    static SiparisYonetimi sy;

    public static void main(String[] args) {
        testKlasorunuTemizle();
        ilkAcilisTesti();
        kayitVeGirisTesti();
        aramaTesti();
        siralamaTesti();
        siparisTesti();
        yenidenFirlatmaTesti();
        yetersizBakiyeTesti();
        kaydetVeTekrarOkuTesti();
        System.out.println("\n*** TÜM SERVİS TESTLERİ BİTTİ ***");
    }

    static void baslik(String metin) {
        System.out.println();
        System.out.println("--- " + metin + " ---");
    }

    // Önceki çalıştırmadan kalan test dosyalarını siler (KAVRAM: File sınıfı).
    static void testKlasorunuTemizle() {
        File klasor = new File(TEST_KLASORU);
        File[] dosyalar = klasor.listFiles();   // klasör yoksa null döner
        if (dosyalar != null) {
            for (File f : dosyalar) {
                f.delete();
            }
        }
    }

    // ------------------------------------------------------------------
    static void ilkAcilisTesti() {
        baslik("İLK AÇILIŞ TESTİ (dosya yok → örnek veri oluşturulur ve dosyaya yazılır)");
        sistem = new EticaretSistemi(TEST_KLASORU);
        ky = sistem.getKullaniciYonetimi();
        uy = sistem.getUrunYonetimi();
        sy = sistem.getSiparisYonetimi();
        System.out.println(ky.tumKullanicilar().size() + " kullanıcı, " + uy.tumUrunler().size() + " ürün yüklendi.");
        dosyayiGoster("kullanicilar.txt");
    }

    // Bir dosyanın içeriğini Scanner ile okuyup ekrana yazar.
    static void dosyayiGoster(String dosyaAdi) {
        System.out.println("[" + TEST_KLASORU + "/" + dosyaAdi + " içeriği]");
        try {
            Scanner okuyucu = new Scanner(new File(TEST_KLASORU, dosyaAdi), "UTF-8");
            while (okuyucu.hasNextLine()) {
                System.out.println("  " + okuyucu.nextLine());
            }
            okuyucu.close();
        } catch (java.io.FileNotFoundException e) {
            System.out.println("  Dosya bulunamadı!");
        }
    }

    // ------------------------------------------------------------------
    static void kayitVeGirisTesti() {
        baslik("KAYIT + GİRİŞ TESTİ (özel istisnalar servis katmanında)");
        girisDene("ali@mail.com", "1234");          // başarılı
        girisDene("ali@mail.com", "yanlis");        // şifre hatalı
        girisDene("yok@mail.com", "1234");          // böyle kullanıcı yok
        girisDene("yeni@eticaret.com", "1234");     // satıcı onaysız

        try {
            ky.musteriKayitOl("Başka Ali", "ali@mail.com", "5678");
        } catch (GecersizGirisException e) {
            System.out.println("Aynı email ile kayıt → " + e.getMessage());
        }

        System.out.println("Onay bekleyen satıcılar: " + ky.onayBekleyenSaticilar().size());
        Satici yeni = ky.onayBekleyenSaticilar().get(0);
        ky.saticiOnayla(yeni);
        System.out.println("Admin '" + yeni.getMagazaAdi() + "' mağazasını onayladı. Tekrar deneniyor:");
        girisDene("yeni@eticaret.com", "1234");
    }

    // Giriş yapar; başarılıysa role göre hangi ekranın açılacağını yazar.
    static void girisDene(String email, String sifre) {
        try {
            Kullanici k = ky.girisYap(email, sifre);
            System.out.println("GİRİŞ BAŞARILI: " + k.getAd() + " → " + acilacakEkran(k));
        } catch (GecersizGirisException e) {
            System.out.println("GecersizGirisException (" + email + ") → " + e.getMessage());
        } catch (SaticiOnaylanmamisException e) {
            System.out.println("SaticiOnaylanmamisException (" + email + ") → " + e.getMessage());
        }
    }

    // KAVRAM: instanceof – Aşama 3'te giriş ekranı da bu şekilde karar verecek.
    static String acilacakEkran(Kullanici k) {
        if (k instanceof Musteri) {
            return "Müşteri ana ekranı";
        } else if (k instanceof Satici) {
            return "Satıcı paneli";
        }
        return "Admin paneli";
    }

    // ------------------------------------------------------------------
    static void aramaTesti() {
        baslik("urunAra() OVERLOADING TESTİ (aynı isim, 3 farklı parametre listesi)");
        System.out.println("urunAra(\"akıllı\")            → isim/kategoride 'akıllı' geçenler:");
        listeYazdir(uy.urunAra("akıllı"));
        System.out.println("urunAra(500.0, 2500.0)       → 500–2500 TL arası:");
        listeYazdir(uy.urunAra(500.0, 2500.0));
        System.out.println("urunAra(\"Kitap\", 200.0)       → 200 TL'ye kadar kitaplar:");
        listeYazdir(uy.urunAra("Kitap", 200.0));
    }

    static void listeYazdir(ArrayList<Urun> liste) {
        for (Urun u : liste) {
            System.out.printf("    %-22s %10.2f TL  [%s]%n", u.getAd(), u.getFiyat(), u.getSatici().getMagazaAdi());
        }
    }

    // ------------------------------------------------------------------
    static void siralamaTesti() {
        baslik("SIRALAMA TESTİ (Collections.sort + compareTo)");
        ArrayList<Urun> giyim = uy.urunAra("Giyim");
        uy.fiyataGoreSirala(giyim, true);
        System.out.println("Giyim – artan:");
        listeYazdir(giyim);
        uy.fiyataGoreSirala(giyim, false);
        System.out.println("Giyim – azalan:");
        listeYazdir(giyim);
    }

    // ------------------------------------------------------------------
    static void siparisTesti() {
        baslik("SİPARİŞ VER TESTİ (tek ödeme → satıcılara göre alt siparişler)");
        Musteri ali = (Musteri) ky.kullaniciBul("ali@mail.com");
        Urun telefon = uy.urunAra("Akıllı Telefon").get(0);
        Urun tisort = uy.urunAra("Tişört").get(0);
        Urun kitap = uy.urunAra("Suç ve Ceza").get(0);
        try {
            ali.getSepet().sepeteEkle(telefon);
            ali.getSepet().sepeteEkle(tisort, 2);
            ali.getSepet().sepeteEkle(kitap, 3);
            System.out.printf("Bakiye önce: %.2f TL, telefon stoğu önce: %d%n", ali.getBakiye(), telefon.getStok());
            Siparis s = sy.siparisVer(ali);
            System.out.println(s);
            System.out.printf("Bakiye sonra: %.2f TL, telefon stoğu sonra: %d, sepet boş mu: %b%n",
                    ali.getBakiye(), telefon.getStok(), ali.getSepet().bosMu());
        } catch (StokYetersizException e) {
            System.out.println("Stok hatası: " + e.getMessage());
        } catch (YetersizBakiyeException e) {
            System.out.println("Bakiye hatası: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    static void yenidenFirlatmaTesti() {
        baslik("İSTİSNAYI YENİDEN FIRLATMA TESTİ (ödeme iade edilir, hata tekrar fırlatılır)");
        Musteri ayse = (Musteri) ky.kullaniciBul("ayse@mail.com");
        Musteri ali = (Musteri) ky.kullaniciBul("ali@mail.com");
        Urun simyaci = uy.urunAra("Simyacı").get(0);   // stokta 3 tane var
        try {
            ayse.getSepet().sepeteEkle(simyaci, 3);      // Ayşe son 3 kitabı sepetine koydu...
            ali.getSepet().sepeteEkle(simyaci, 1);
            sy.siparisVer(ali);                          // ...ama Ali önce davrandı, stok 2'ye düştü.
            System.out.printf("Ali 1 Simyacı aldı. Kalan stok: %d. Ayşe'nin bakiyesi: %.2f TL%n",
                    simyaci.getStok(), ayse.getBakiye());
            sy.siparisVer(ayse);                         // stok yetmez → istisna
        } catch (StokYetersizException e) {
            System.out.println("Ayşe'nin siparişi başarısız → " + e.getMessage());
            System.out.printf("Ayşe'nin bakiyesi iade edildi mi? Şu an: %.2f TL%n", ayse.getBakiye());
        } catch (YetersizBakiyeException e) {
            System.out.println("Bakiye hatası: " + e.getMessage());
        }
        ayse.getSepet().bosalt();
    }

    // ------------------------------------------------------------------
    static void yetersizBakiyeTesti() {
        baslik("YETERSİZ BAKİYE TESTİ");
        Musteri ayse = (Musteri) ky.kullaniciBul("ayse@mail.com");
        Urun laptop = uy.urunAra("Dizüstü").get(0);
        try {
            ayse.getSepet().sepeteEkle(laptop);
            sy.siparisVer(ayse);
        } catch (YetersizBakiyeException e) {
            System.out.println("YetersizBakiyeException → " + e.getMessage());
            System.out.printf("Eksik tutar: %.2f TL%n", e.getEksikTutar());
        } catch (StokYetersizException e) {
            System.out.println("Stok hatası: " + e.getMessage());
        } finally {
            ayse.getSepet().bosalt();
            System.out.println("finally: Ayşe'nin sepeti boşaltıldı.");
        }
    }

    // ------------------------------------------------------------------
    static void kaydetVeTekrarOkuTesti() {
        baslik("DOSYAYA KAYDET + TEKRAR OKU TESTİ (program kapanıp açılmış gibi)");
        Urun telefon = uy.urunAra("Akıllı Telefon").get(0);
        telefon.setFiyat(13999);   // sipariş verildikten SONRA fiyat değişti
        sistem.verileriKaydet();
        dosyayiGoster("siparisler.txt");

        // Yeni bir sistem nesnesi = programı yeniden açmak gibi. Her şey dosyadan okunur.
        EticaretSistemi yeniSistem = new EticaretSistemi(TEST_KLASORU);
        Musteri ali = (Musteri) yeniSistem.getKullaniciYonetimi().kullaniciBul("ali@mail.com");
        Urun dosyadakiTelefon = yeniSistem.getUrunYonetimi().urunAra("Akıllı Telefon").get(0);
        Urun siparistekiTelefon = ali.getSiparisler().get(0).getAltSiparisler().get(0).getKalemler().get(0).getUrun();

        System.out.printf("Dosyadan okunan Ali: bakiye %.2f TL, %d sipariş%n", ali.getBakiye(), ali.getSiparisler().size());
        System.out.println("Mağazadaki telefon fiyatı : " + dosyadakiTelefon.getFiyat() + " (yeni fiyat)");
        System.out.println("Siparişteki telefon fiyatı: " + siparistekiTelefon.getFiyat() + " (sipariş anındaki fiyat korundu)");
        System.out.println("Simyacı stoğu dosyadan    : " + yeniSistem.getUrunYonetimi().urunAra("Simyacı").get(0).getStok());
        System.out.println();
        Satici tekno = (Satici) yeniSistem.getKullaniciYonetimi().kullaniciBul("tekno@eticaret.com");
        System.out.println(tekno.raporOlustur());
        System.out.println();
        System.out.println(yeniSistem.getSiparisYonetimi().raporOlustur());
    }
}
