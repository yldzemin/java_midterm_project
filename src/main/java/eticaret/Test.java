package eticaret;

import java.util.ArrayList;
import java.util.Collections;

import eticaret.arayuzler.Indirimli;
import eticaret.arayuzler.Kaydedilebilir;
import eticaret.arayuzler.Raporlanabilir;
import eticaret.istisnalar.GecersizGirisException;
import eticaret.istisnalar.SaticiOnaylanmamisException;
import eticaret.istisnalar.StokYetersizException;
import eticaret.istisnalar.YetersizBakiyeException;
import eticaret.model.Admin;
import eticaret.model.AltSiparis;
import eticaret.model.ElektronikUrun;
import eticaret.model.GiyimUrunu;
import eticaret.model.KitapUrunu;
import eticaret.model.Kullanici;
import eticaret.model.Musteri;
import eticaret.model.Satici;
import eticaret.model.Siparis;
import eticaret.model.Urun;

// Konsol testi: model sınıflarındaki NYP kavramlarını tek tek dener.
// Her bölüm bir başlıkla başlar; çıktıda hangi kavramın denendiği kolayca görülür.
public class Test {

    // Testlerde ortak kullanılan nesneler (static: main gibi static metotlardan erişebilmek için).
    static Admin admin;
    static Satici tekno, moda, kitapci;
    static Musteri ali, ayse;
    static ElektronikUrun telefon, kulaklik;
    static GiyimUrunu tisort;
    static KitapUrunu roman;
    static ArrayList<Kullanici> kullanicilar = new ArrayList<Kullanici>();
    static ArrayList<Urun> urunler = new ArrayList<Urun>();

    public static void main(String[] args) {
        nesneleriOlustur();
        kapsullemeTesti();
        staticTesti();
        kalitimVeToStringTesti();
        polymorphismTesti();
        instanceofVeCastingTesti();
        abstractTesti();
        interfaceTesti();
        equalsTesti();
        comparableTesti();
        overloadingTesti();
        cloneableTesti();
        ozelIstisnaTesti();
        siparisTesti();
        System.out.println("\n*** TÜM TESTLER BİTTİ ***");
    }

    static void baslik(String metin) {
        System.out.println();
        System.out.println("--- " + metin + " ---");
    }

    // ------------------------------------------------------------------
    static void nesneleriOlustur() {
        baslik("CONSTRUCTOR TESTİ (nesneler oluşturuluyor)");
        admin = new Admin("Yönetici", "admin@site.com", "admin123");
        tekno = new Satici("Mehmet", "mehmet@tekno.com", "1234", "TeknoDünya");
        moda = new Satici("Zeynep", "zeynep@moda.com", "1234", "ModaButik");
        kitapci = new Satici("Ahmet", "ahmet@kitap.com", "1234", "KitapKurdu");
        // Constructor overloading: Ali bakiye ile, Ayşe bakiyesiz (0) oluşturuluyor.
        ali = new Musteri("Ali", "ali@mail.com", "1234", 20000);
        ayse = new Musteri("Ayşe", "ayse@mail.com", "1234");

        // ElektronikUrun constructor overloading: kulaklıkta garanti verilmedi → varsayılan 24 ay.
        telefon = new ElektronikUrun("Akıllı Telefon", 15000, 5, tekno, 36);
        kulaklik = new ElektronikUrun("Kablosuz Kulaklık", 1200, 10, tekno);
        tisort = new GiyimUrunu("Pamuklu Tişört", 250, 20, moda, "M");
        roman = new KitapUrunu("Suç ve Ceza", 180, 2, kitapci, "Dostoyevski");

        tekno.urunEkle(telefon);
        tekno.urunEkle(kulaklik);
        moda.urunEkle(tisort);
        kitapci.urunEkle(roman);

        // KAVRAM: Upcasting – Admin/Satici/Musteri nesneleri Kullanici tipindeki listeye konuyor.
        kullanicilar.add(admin);
        kullanicilar.add(tekno);
        kullanicilar.add(moda);
        kullanicilar.add(kitapci);
        kullanicilar.add(ali);
        kullanicilar.add(ayse);

        urunler.add(telefon);
        urunler.add(kulaklik);
        urunler.add(tisort);
        urunler.add(roman);
        System.out.println(kullanicilar.size() + " kullanıcı ve " + urunler.size() + " ürün oluşturuldu.");
        System.out.println("Kulaklık garantisi (verilmedi, varsayılan): " + kulaklik.getGarantiSuresiAy() + " ay");
    }

    // ------------------------------------------------------------------
    static void kapsullemeTesti() {
        baslik("KAPSÜLLEME TESTİ (private alan + setter kontrolü)");
        System.out.println("Telefonun fiyatı (getter ile): " + telefon.getFiyat());
        try {
            telefon.setFiyat(-500);   // setter negatif fiyatı kabul etmez
        } catch (IllegalArgumentException e) {
            // IllegalArgumentException UNCHECKED istisnadır; yakalamak zorunlu değil ama yakaladık.
            System.out.println("Hata yakalandı: " + e.getMessage());
        }
        System.out.println("Fiyat değişmedi: " + telefon.getFiyat());
        // telefon.fiyat = -500;  → DERLENMEZ, çünkü fiyat private.
    }

    // ------------------------------------------------------------------
    static void staticTesti() {
        baslik("STATIC TESTİ (otomatik artan ID)");
        for (Kullanici k : kullanicilar) {
            System.out.println(k.getAd() + " → ID: " + k.getId());
        }
        System.out.println("Ürün ID'leri ayrı sayaçtan: " + telefon.getId() + ", " + kulaklik.getId()
                + ", " + tisort.getId() + ", " + roman.getId());
    }

    // ------------------------------------------------------------------
    static void kalitimVeToStringTesti() {
        baslik("KALITIM + toString() OVERRIDE + super.toString() TESTİ");
        // Musteri, Kullanici'nın toString()'ini super.toString() ile çağırıp bakiyeyi ekliyor.
        System.out.println(ali);
        System.out.println(tekno);
        System.out.println(admin);   // Admin toString yazmadı → Kullanici'daki kullanıldı (miras)
    }

    // ------------------------------------------------------------------
    static void polymorphismTesti() {
        baslik("POLYMORPHISM TESTİ (aynı metot, farklı davranış)");
        // KAVRAM: Polymorphism / dynamic binding – liste tipi Urun, ama her elemanda
        // gerçek türün (Elektronik/Giyim/Kitap) kargoUcretiHesapla() metodu çalışır.
        for (Urun u : urunler) {
            System.out.printf("%-20s → kargo: %.2f TL%n", u.getAd(), u.kargoUcretiHesapla());
        }
        System.out.println("(Telefon 5000 TL üstü olduğu için kargosu bedava)");
        for (Kullanici k : kullanicilar) {
            System.out.println(k.getAd() + " → rolGetir(): " + k.rolGetir());
        }
    }

    // ------------------------------------------------------------------
    static void instanceofVeCastingTesti() {
        baslik("INSTANCEOF + CASTING TESTİ");
        for (Kullanici k : kullanicilar) {
            // KAVRAM: instanceof – nesnenin gerçek türünü kontrol eder.
            if (k instanceof Satici) {
                // KAVRAM: Downcasting – Kullanici referansını Satici'ya çeviriyoruz ki
                // getMagazaAdi() gibi satıcıya özel metotları çağırabilelim.
                Satici s = (Satici) k;
                System.out.println("Satıcı: " + s.getAd() + " → Mağaza: " + s.getMagazaAdi());
            } else if (k instanceof Musteri) {
                Musteri m = (Musteri) k;
                System.out.printf("Müşteri: %s → Bakiye: %.2f TL%n", m.getAd(), m.getBakiye());
            }
        }
        System.out.println("Hangi ürünlere indirim yapılabilir?");
        for (Urun u : urunler) {
            if (u instanceof Indirimli) {
                System.out.println("  EVET → " + u.getAd());
            } else {
                System.out.println("  HAYIR → " + u.getAd() + " (Indirimli arayüzünü uygulamıyor)");
            }
        }
    }

    // ------------------------------------------------------------------
    static void abstractTesti() {
        baslik("ABSTRACT SINIF TESTİ");
        // Urun u = new Urun("x", 10, 1, tekno);   → DERLENMEZ: "Urun is abstract; cannot be instantiated"
        System.out.println("'new Urun(...)' ve 'new Kullanici(...)' yazılamaz, çünkü ikisi de abstract.");
        System.out.println("Ama Urun tipinde değişken tanımlanabilir:");
        Urun u = roman;   // KAVRAM: Upcasting – KitapUrunu nesnesi Urun tipindeki değişkende
        System.out.println("  Urun u = roman; → u.kargoUcretiHesapla() = " + u.kargoUcretiHesapla());
    }

    // ------------------------------------------------------------------
    static void interfaceTesti() {
        baslik("INTERFACE TESTİ (sabit, default metot, indirim)");
        System.out.println("Arayüz sabiti KOMISYON_ORANI = " + Raporlanabilir.KOMISYON_ORANI);
        System.out.println("Arayüz sabiti AYIRAC = \"" + Kaydedilebilir.AYIRAC + "\"");

        System.out.println("default metot konsolaYazdir() – sınıflar yazmadı, arayüzden hazır geldi:");
        ali.konsolaYazdir();
        tekno.konsolaYazdir();
        telefon.konsolaYazdir();

        System.out.println("Indirimli arayüzü – her sınıfın kendi kuralı var:");
        tisort.indirimUygula(0.50);
        System.out.println("  Tişörte %50 indirim → " + tisort.getFiyat() + " TL");
        try {
            telefon.indirimUygula(0.50);   // elektronikte en fazla %30
        } catch (IllegalArgumentException e) {
            System.out.println("  Telefona %50 indirim → HATA: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    static void equalsTesti() {
        baslik("equals() OVERRIDE TESTİ");
        // Email'i farklı harflerle yazdık; setEmail() küçük harfe çevirdiği için ali@mail.com ile aynı olur.
        // (Büyük I kullanmadık: dili Türkçe olan bilgisayarda toLowerCase() I harfini ı yapar.)
        Musteri kopyaAli = new Musteri("Ali Başka", "Ali@Mail.com", "9999");
        // == iki referansın AYNI NESNE olup olmadığına bakar; equals'ı biz email'e göre yazdık.
        System.out.println("ali == kopyaAli      : " + (ali == kopyaAli));
        System.out.println("ali.equals(kopyaAli) : " + ali.equals(kopyaAli) + "  (email aynı → aynı kullanıcı)");
        System.out.println("ali.equals(ayse)     : " + ali.equals(ayse));
    }

    // ------------------------------------------------------------------
    static void comparableTesti() {
        baslik("COMPARABLE / compareTo TESTİ (fiyata göre sıralama)");
        System.out.println("telefon.compareTo(roman) = " + telefon.compareTo(roman) + " (pozitif → telefon daha pahalı)");
        System.out.println("roman.compareTo(telefon) = " + roman.compareTo(telefon) + " (negatif → roman daha ucuz)");

        ArrayList<Urun> sirali = new ArrayList<Urun>(urunler);
        // Collections.sort(liste): Java'nın hazır sıralama metodu. Listedeki elemanları
        // ikişer ikişer karşılaştırırken bizim yazdığımız compareTo() metodunu çağırır:
        // a.compareTo(b) negatifse a öne, pozitifse b öne geçer. Sonuç: ucuzdan pahalıya.
        // (Bu yüzden Urun, Comparable<Urun> arayüzünü uygulamak zorunda; yoksa sort() hata verir.)
        Collections.sort(sirali);
        System.out.println("Artan fiyat:");
        listeYazdir(sirali);

        // Collections.reverse(liste): listeyi ters çevirir. Zaten artan sıralı olduğu için
        // ters çevirince pahalıdan ucuza (azalan) sıralanmış olur.
        Collections.reverse(sirali);
        System.out.println("Azalan fiyat:");
        listeYazdir(sirali);
    }

    static void listeYazdir(ArrayList<Urun> liste) {
        for (Urun u : liste) {
            System.out.printf("  %-20s %10.2f TL%n", u.getAd(), u.getFiyat());
        }
    }

    // ------------------------------------------------------------------
    static void overloadingTesti() {
        baslik("METHOD OVERLOADING TESTİ (aynı isim, farklı parametre)");
        try {
            ayse.getSepet().sepeteEkle(kulaklik);        // sepeteEkle(Urun)      → 1 adet
            ayse.getSepet().sepeteEkle(tisort, 3);       // sepeteEkle(Urun, int) → 3 adet
            System.out.println(ayse.getSepet());
            ayse.getSepet().bosalt();
        } catch (StokYetersizException e) {
            System.out.println("Hata: " + e.getMessage());
        }
        System.out.println("(urunAra(...) overloading örnekleri UrunYonetimi sınıfında, testi ServisTest'te.)");
    }

    // ------------------------------------------------------------------
    static void cloneableTesti() {
        baslik("CLONEABLE TESTİ (sığ kopya / derin kopya)");
        Urun kopya = kulaklik.clone();
        System.out.println("kopya == kulaklik      : " + (kopya == kulaklik) + "  (farklı nesneler)");
        System.out.println("kopya.equals(kulaklik) : " + kopya.equals(kulaklik) + "  (ID aynı)");

        kulaklik.setFiyat(1500);
        System.out.println("Orijinal fiyat 1500 yapıldı → orijinal: " + kulaklik.getFiyat()
                + ", kopya: " + kopya.getFiyat() + "  (ilkel alanlar bağımsız)");

        // Sığ kopya: satici alanı nesne olduğu için sadece REFERANS kopyalandı.
        System.out.println("kopya.getSatici() == kulaklik.getSatici() : "
                + (kopya.getSatici() == kulaklik.getSatici()) + "  (AYNI Satici nesnesi → sığ kopya)");

        listeKopyalamaOrnegi();
    }

    // Sığ ve derin kopya farkını bir ArrayList üzerinde gösterir.
    static void listeKopyalamaOrnegi() {
        System.out.println("Liste örneği:");
        ArrayList<Urun> orijinal = new ArrayList<Urun>();
        orijinal.add(roman);

        // SIĞ KOPYA: yeni liste oluşur ama içindeki ürünler AYNI nesnelerdir.
        ArrayList<Urun> sigKopya = new ArrayList<Urun>(orijinal);

        // DERİN KOPYA: yeni liste + her ürünün de kopyası (clone) eklenir.
        ArrayList<Urun> derinKopya = new ArrayList<Urun>();
        for (Urun u : orijinal) {
            derinKopya.add(u.clone());
        }

        roman.setFiyat(999);
        System.out.println("  Orijinal romanın fiyatı 999 yapıldı.");
        System.out.println("  Sığ kopyadaki fiyat  : " + sigKopya.get(0).getFiyat() + "  (etkilendi)");
        System.out.println("  Derin kopyadaki fiyat: " + derinKopya.get(0).getFiyat() + "  (etkilenmedi)");
        roman.setFiyat(180);   // eski haline getir
    }

    // ------------------------------------------------------------------
    static void ozelIstisnaTesti() {
        baslik("ÖZEL İSTİSNA TESTİ (throw / throws / try-catch-finally)");
        // 1) Yanlış şifre
        try {
            ali.girisKontrol("yanlis");
        } catch (GecersizGirisException e) {
            System.out.println("GecersizGirisException → " + e.getMessage());
        }

        // 2) Onaylanmamış satıcı, sonra onaylanınca hata vermemesi
        try {
            tekno.onayKontrol();
        } catch (SaticiOnaylanmamisException e) {
            System.out.println("SaticiOnaylanmamisException → " + e.getMessage());
        }
        tekno.onayla();
        moda.onayla();
        kitapci.onayla();
        System.out.println("Admin satıcıları onayladı. TeknoDünya onaylı mı? " + tekno.onayliMi());

        // 3) Stok yetersiz – finally her durumda çalışır
        try {
            ayse.getSepet().sepeteEkle(roman, 5);   // stokta 2 tane var
            System.out.println("Bu satır yazılmaz, çünkü bir üst satır istisna fırlattı.");
        } catch (StokYetersizException e) {
            System.out.println("StokYetersizException → " + e.getMessage());
        } finally {
            System.out.println("finally bloğu: hata olsa da olmasa da çalışır.");
        }

        // 4) Yetersiz bakiye – istisna ek bilgi (eksik tutar) taşıyor
        try {
            ayse.bakiyedenDus(500);
        } catch (YetersizBakiyeException e) {
            System.out.println("YetersizBakiyeException → " + e.getMessage());
            System.out.printf("  Eksik tutar (istisnanın kendi alanı): %.2f TL%n", e.getEksikTutar());
        }
    }

    // ------------------------------------------------------------------
    static void siparisTesti() {
        baslik("ÇOK SATICILI SİPARİŞ TESTİ (alt siparişler + clone + Calendar + Random)");
        try {
            sepetiDoldur();
            Siparis siparis = new Siparis(ali, ali.getSepet());
            // Uygulamada bu adımları SiparisYonetimi.siparisVer() yapar; burada elle deniyoruz:
            ali.bakiyedenDus(siparis.toplamTutar());
            stoklariDusur(siparis);
            ali.siparisEkle(siparis);
            for (AltSiparis alt : siparis.getAltSiparisler()) {
                alt.getSatici().altSiparisEkle(alt);
            }
            ali.getSepet().bosalt();
            System.out.println(siparis);
            System.out.printf("Ali'nin kalan bakiyesi: %.2f TL%n", ali.getBakiye());
            fiyatDegisimiGoster(siparis);
            raporlariGoster();
        } catch (StokYetersizException e) {
            // KAVRAM: Birden fazla catch – hangi istisna oluşursa onun bloğu çalışır.
            System.out.println("Stok hatası: " + e.getMessage());
        } catch (YetersizBakiyeException e) {
            System.out.println("Bakiye hatası: " + e.getMessage());
        }
    }

    static void sepetiDoldur() throws StokYetersizException {
        // Sepette 3 farklı satıcının ürünü var.
        ali.getSepet().sepeteEkle(telefon);
        ali.getSepet().sepeteEkle(kulaklik, 2);
        ali.getSepet().sepeteEkle(tisort, 2);
        ali.getSepet().sepeteEkle(roman);
        System.out.println(ali.getSepet());
    }

    static void stoklariDusur(Siparis siparis) throws StokYetersizException {
        for (AltSiparis alt : siparis.getAltSiparisler()) {
            for (int i = 0; i < alt.getKalemler().size(); i++) {
                // Kalemdeki ürün bir KOPYA; stok gerçek üründen düşülmeli, onu satıcının listesinde buluyoruz.
                Urun kopya = alt.getKalemler().get(i).getUrun();
                int index = alt.getSatici().getUrunler().indexOf(kopya);   // indexOf da equals() kullanır
                Urun gercek = alt.getSatici().getUrunler().get(index);
                gercek.stokDusur(alt.getKalemler().get(i).getAdet());
            }
        }
    }

    static void fiyatDegisimiGoster(Siparis siparis) {
        System.out.println();
        telefon.setFiyat(12000);
        Urun siparistekiTelefon = siparis.getAltSiparisler().get(0).getKalemler().get(0).getUrun();
        System.out.println("Satıcı telefonun fiyatını 12000 TL'ye düşürdü.");
        System.out.println("  Mağazadaki telefon fiyatı : " + telefon.getFiyat());
        System.out.println("  Siparişteki telefon fiyatı: " + siparistekiTelefon.getFiyat()
                + "  (clone sayesinde değişmedi)");
        System.out.println("  Telefonun kalan stoğu     : " + telefon.getStok());
    }

    static void raporlariGoster() {
        baslik("RAPORLANABILIR TESTİ (her satıcı sadece kendi kısmını görür)");
        for (Kullanici k : kullanicilar) {
            if (k instanceof Raporlanabilir) {
                // KAVRAM: Arayüz tipine casting – Satici'yı Raporlanabilir olarak kullanıyoruz.
                Raporlanabilir r = (Raporlanabilir) k;
                System.out.println(r.raporOlustur());
                System.out.println();
            }
        }
    }
}
