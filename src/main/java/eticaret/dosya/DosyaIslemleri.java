package eticaret.dosya;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.GregorianCalendar;
import java.util.Scanner;

import eticaret.arayuzler.Kaydedilebilir;
import eticaret.model.Admin;
import eticaret.model.AltSiparis;
import eticaret.model.ElektronikUrun;
import eticaret.model.GiyimUrunu;
import eticaret.model.KitapUrunu;
import eticaret.model.Kullanici;
import eticaret.model.Musteri;
import eticaret.model.Satici;
import eticaret.model.SepetKalemi;
import eticaret.model.Siparis;
import eticaret.model.Urun;

// Verileri metin dosyalarına yazar ve uygulama açılırken geri okur.
// KAVRAM: Dosya işlemleri – yazmak için PrintWriter, okumak için Scanner, klasör/dosya için File.
//
// Dosya biçimi: her satır bir nesne, alanlar ";" ile ayrılır. Örnek:
//   kullanicilar.txt → MUSTERI;5;Ali;ali@mail.com;1234;20000.0
//   urunler.txt      → Elektronik;1;Akıllı Telefon;15000.0;5;2;36
//   siparisler.txt   → SIPARIS;1;5;1764671520000;TR123456
//                      KALEM;1;Elektronik;1;Akıllı Telefon;15000.0;5;2;36   (siparişin altındaki satırlar)
public class DosyaIslemleri {

    public static final String KULLANICI_DOSYASI = "kullanicilar.txt";
    public static final String URUN_DOSYASI = "urunler.txt";
    public static final String SIPARIS_DOSYASI = "siparisler.txt";

    private String klasorYolu;   // Ör: "veriler"

    public DosyaIslemleri(String klasorYolu) {
        this.klasorYolu = klasorYolu;
        // KAVRAM: File sınıfı – klasör yoksa oluşturuyoruz.
        File klasor = new File(klasorYolu);
        if (!klasor.exists()) {
            klasor.mkdirs();
        }
    }

    // =====================================================================
    //  GENEL YAZMA / OKUMA
    // =====================================================================

    // Verilen satırları dosyaya yazar (dosya varsa üzerine yazar).
    // KAVRAM: try-catch-finally – PrintWriter oluşturulamazsa FileNotFoundException yakalanır;
    // finally bloğu hata olsa da olmasa da çalışır ve dosyayı kapatır (kapatılmazsa veriler yazılmayabilir).
    private void satirlariYaz(String dosyaAdi, ArrayList<String> satirlar) {
        PrintWriter yazici = null;
        try {
            yazici = new PrintWriter(new File(klasorYolu, dosyaAdi), "UTF-8");
            for (String satir : satirlar) {
                yazici.println(satir);
            }
        } catch (FileNotFoundException e) {
            System.out.println("Dosyaya yazılamadı: " + dosyaAdi + " → " + e.getMessage());
        } catch (UnsupportedEncodingException e) {
            // UTF-8 her Java'da vardır, bu hata pratikte oluşmaz; yine de checked olduğu için yakalıyoruz.
            System.out.println("Karakter kodlaması hatası: " + e.getMessage());
        } finally {
            if (yazici != null) {
                yazici.close();
            }
        }
    }

    // Dosyadaki tüm satırları okur. Dosya yoksa boş liste döner (ilk açılışta dosya olmaz).
    private ArrayList<String> satirlariOku(String dosyaAdi) {
        ArrayList<String> satirlar = new ArrayList<String>();
        Scanner okuyucu = null;
        try {
            okuyucu = new Scanner(new File(klasorYolu, dosyaAdi), "UTF-8");
            while (okuyucu.hasNextLine()) {
                String satir = okuyucu.nextLine().trim();
                if (!satir.isEmpty()) {
                    satirlar.add(satir);
                }
            }
        } catch (FileNotFoundException e) {
            // KAVRAM: Checked istisna – Scanner(File) dosya yoksa FileNotFoundException fırlatır.
            System.out.println("Dosya bulunamadı, boş başlanıyor: " + dosyaAdi);
        } finally {
            if (okuyucu != null) {
                okuyucu.close();
            }
        }
        return satirlar;
    }

    // Satırı ";" işaretlerinden böler. Ör: "Kitap;3;Suç ve Ceza" → {"Kitap", "3", "Suç ve Ceza"}
    // split'teki -1: satırın sonundaki boş alanlar da atılmadan diziye konsun (ör. yazar boşsa).
    private String[] parcala(String satir) {
        return satir.split(Kaydedilebilir.AYIRAC, -1);
    }

    // =====================================================================
    //  KULLANICILAR
    // =====================================================================

    public void kullanicilariKaydet(ArrayList<Kullanici> kullanicilar) {
        ArrayList<String> satirlar = new ArrayList<String>();
        for (Kullanici k : kullanicilar) {
            // KAVRAM: Polymorphism – her kullanıcı türünün kendi dosyaSatiriOlustur() metodu çalışır
            // (Musteri bakiyeyi, Satici mağaza adını ekler).
            satirlar.add(k.dosyaSatiriOlustur());
        }
        satirlariYaz(KULLANICI_DOSYASI, satirlar);
    }

    public ArrayList<Kullanici> kullanicilariOku() {
        ArrayList<Kullanici> kullanicilar = new ArrayList<Kullanici>();
        for (String satir : satirlariOku(KULLANICI_DOSYASI)) {
            try {
                kullanicilar.add(kullaniciOlustur(parcala(satir)));
            } catch (RuntimeException e) {
                // NumberFormatException (sayı yerine yazı) veya ArrayIndexOutOfBoundsException (eksik alan)
                // gibi UNCHECKED istisnalar. Bozuk satır atlanır, program çökmez.
                System.out.println("Bozuk kullanıcı satırı atlandı: " + satir);
            }
        }
        return kullanicilar;
    }

    // Satırın ilk alanı (rol) hangi sınıftan nesne oluşturulacağını belirler.
    // p = parçalar: [0]rol [1]id [2]ad [3]email [4]sifre [5..] role özel alanlar
    private Kullanici kullaniciOlustur(String[] p) {
        int id = Integer.parseInt(p[1]);
        // KAVRAM: switch-case (String ile)
        switch (p[0]) {
            case "MUSTERI":
                return new Musteri(id, p[2], p[3], p[4], Double.parseDouble(p[5]));
            case "SATICI":
                return new Satici(id, p[2], p[3], p[4], p[5], p[6]);
            case "ADMIN":
                return new Admin(id, p[2], p[3], p[4]);
            default:
                throw new IllegalArgumentException("Bilinmeyen rol: " + p[0]);
        }
    }

    // =====================================================================
    //  ÜRÜNLER
    // =====================================================================

    public void urunleriKaydet(ArrayList<Urun> urunler) {
        ArrayList<String> satirlar = new ArrayList<String>();
        for (Urun u : urunler) {
            satirlar.add(u.dosyaSatiriOlustur());
        }
        satirlariYaz(URUN_DOSYASI, satirlar);
    }

    // Ürünler satıcılarına bağlanacağı için kullanıcı listesine ihtiyaç var.
    public ArrayList<Urun> urunleriOku(ArrayList<Kullanici> kullanicilar) {
        ArrayList<Urun> urunler = new ArrayList<Urun>();
        for (String satir : satirlariOku(URUN_DOSYASI)) {
            try {
                Urun urun = urunOlustur(parcala(satir), 0, kullanicilar);
                urunler.add(urun);
                urun.getSatici().urunEkle(urun);   // satıcının kendi listesine de ekle
            } catch (RuntimeException e) {
                System.out.println("Bozuk ürün satırı atlandı: " + satir);
            }
        }
        return urunler;
    }

    // Ürün alanları dizinin "bas" konumundan başlar. (Sipariş KALEM satırlarında ürün alanları
    // baştan değil 2. konumdan başladığı için aynı metodu orada da kullanabiliyoruz.)
    // [bas]kategori [bas+1]id [bas+2]ad [bas+3]fiyat [bas+4]stok [bas+5]saticiId [bas+6]özel alan
    private Urun urunOlustur(String[] p, int bas, ArrayList<Kullanici> kullanicilar) {
        int id = Integer.parseInt(p[bas + 1]);
        String ad = p[bas + 2];
        double fiyat = Double.parseDouble(p[bas + 3]);
        int stok = Integer.parseInt(p[bas + 4]);
        Satici satici = saticiBul(kullanicilar, Integer.parseInt(p[bas + 5]));
        String ozelAlan = p[bas + 6];

        switch (p[bas]) {
            case "Elektronik":
                return new ElektronikUrun(id, ad, fiyat, stok, satici, Integer.parseInt(ozelAlan));
            case "Giyim":
                return new GiyimUrunu(id, ad, fiyat, stok, satici, ozelAlan);
            case "Kitap":
                return new KitapUrunu(id, ad, fiyat, stok, satici, ozelAlan);
            default:
                throw new IllegalArgumentException("Bilinmeyen kategori: " + p[bas]);
        }
    }

    // KAVRAM: instanceof + casting – ID'si verilen kullanıcıyı bulup Satici'ya çevirir.
    private Satici saticiBul(ArrayList<Kullanici> kullanicilar, int id) {
        for (Kullanici k : kullanicilar) {
            if (k.getId() == id && k instanceof Satici) {
                return (Satici) k;
            }
        }
        throw new IllegalArgumentException("Satıcı bulunamadı, id: " + id);
    }

    private Musteri musteriBul(ArrayList<Kullanici> kullanicilar, int id) {
        for (Kullanici k : kullanicilar) {
            if (k.getId() == id && k instanceof Musteri) {
                return (Musteri) k;
            }
        }
        throw new IllegalArgumentException("Müşteri bulunamadı, id: " + id);
    }

    // =====================================================================
    //  SİPARİŞLER
    // =====================================================================

    // Her sipariş için önce bir SIPARIS satırı, altına her kalem için bir KALEM satırı yazılır.
    // KALEM satırında ürünün sipariş anındaki KOPYASININ bilgileri (eski fiyatı) saklanır.
    public void siparisleriKaydet(ArrayList<Siparis> siparisler) {
        ArrayList<String> satirlar = new ArrayList<String>();
        for (Siparis s : siparisler) {
            satirlar.add(s.dosyaSatiriOlustur());
            for (AltSiparis alt : s.getAltSiparisler()) {
                for (SepetKalemi kalem : alt.getKalemler()) {
                    satirlar.add("KALEM" + Kaydedilebilir.AYIRAC + kalem.getAdet()
                            + Kaydedilebilir.AYIRAC + kalem.getUrun().dosyaSatiriOlustur());
                }
            }
        }
        satirlariYaz(SIPARIS_DOSYASI, satirlar);
    }

    // Siparişleri okur ve her siparişi müşterisinin geçmişine, alt siparişleri de satıcılarına dağıtır.
    public ArrayList<Siparis> siparisleriOku(ArrayList<Kullanici> kullanicilar) {
        ArrayList<Siparis> siparisler = new ArrayList<Siparis>();
        Siparis sonSiparis = null;   // KALEM satırları en son okunan siparişe aittir
        for (String satir : satirlariOku(SIPARIS_DOSYASI)) {
            try {
                String[] p = parcala(satir);
                if (p[0].equals("SIPARIS")) {
                    sonSiparis = siparisOlustur(p, kullanicilar);
                    siparisler.add(sonSiparis);
                } else if (p[0].equals("KALEM") && sonSiparis != null) {
                    Urun urunKopyasi = urunOlustur(p, 2, kullanicilar);
                    sonSiparis.kalemEkle(new SepetKalemi(urunKopyasi, Integer.parseInt(p[1])));
                }
            } catch (RuntimeException e) {
                System.out.println("Bozuk sipariş satırı atlandı: " + satir);
            }
        }
        siparisleriDagit(siparisler);
        return siparisler;
    }

    // p: [0]SIPARIS [1]id [2]musteriId [3]tarih(milisaniye) [4]takipNo
    private Siparis siparisOlustur(String[] p, ArrayList<Kullanici> kullanicilar) {
        Musteri musteri = musteriBul(kullanicilar, Integer.parseInt(p[2]));
        // KAVRAM: GregorianCalendar – milisaniyeden tarihi geri oluşturuyoruz.
        GregorianCalendar tarih = new GregorianCalendar();
        tarih.setTimeInMillis(Long.parseLong(p[3]));
        return new Siparis(Integer.parseInt(p[1]), musteri, tarih, p[4]);
    }

    private void siparisleriDagit(ArrayList<Siparis> siparisler) {
        for (Siparis s : siparisler) {
            s.getMusteri().siparisEkle(s);
            for (AltSiparis alt : s.getAltSiparisler()) {
                alt.getSatici().altSiparisEkle(alt);
            }
        }
    }
}
