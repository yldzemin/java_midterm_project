package eticaret.model;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Random;

import eticaret.arayuzler.Kaydedilebilir;

// Müşterinin tek seferde verdiği sipariş. İçinde satıcı başına bir AltSiparis bulunur.
public class Siparis implements Kaydedilebilir {

    private static int sonId = 0;
    // KAVRAM: Random – Java'nın hazır sınıfı; kargo takip numarası üretmek için.
    // static: tüm siparişler tek bir Random nesnesini paylaşır.
    private static Random rastgele = new Random();

    private final int id;
    private Musteri musteri;
    // KAVRAM: GregorianCalendar – sipariş tarihini tutar (Calendar sınıfının alt sınıfı).
    private GregorianCalendar tarih;
    private String kargoTakipNo;
    private ArrayList<AltSiparis> altSiparisler;

    // Sepetten yeni sipariş oluşturur: sepeti satıcılara göre alt siparişlere böler.
    // (Stok ve bakiye kontrolleri SiparisYonetimi.siparisVer() içinde yapılır.)
    public Siparis(Musteri musteri, Sepet sepet) {
        sonId++;
        this.id = sonId;
        this.musteri = musteri;
        this.tarih = new GregorianCalendar();   // şu anki tarih ve saat
        this.kargoTakipNo = takipNoUret();
        this.altSiparisler = new ArrayList<AltSiparis>();
        sepettenAltSiparisleriOlustur(sepet);
    }

    // KAVRAM: Constructor overloading – dosyadan okurken kullanılır: ID, tarih ve takip no
    // dosyadaki gibi korunur. Alt siparişler sonra kalemEkle(...) ile tek tek doldurulur.
    public Siparis(int id, Musteri musteri, GregorianCalendar tarih, String kargoTakipNo) {
        this.id = id;
        if (id > sonId) {
            sonId = id;
        }
        this.musteri = musteri;
        this.tarih = tarih;
        this.kargoTakipNo = kargoTakipNo;
        this.altSiparisler = new ArrayList<AltSiparis>();
    }

    // "TR" + 6 haneli rastgele sayı. nextInt(900000) → 0..899999, +100000 → 100000..999999
    private String takipNoUret() {
        return "TR" + (100000 + rastgele.nextInt(900000));
    }

    private void sepettenAltSiparisleriOlustur(Sepet sepet) {
        for (SepetKalemi kalem : sepet.getKalemler()) {
            // KAVRAM: Cloneable – ürünün o anki halinin KOPYASI siparişe konur.
            // Satıcı sonradan fiyatı değiştirse bile bu siparişteki fiyat aynı kalır.
            Urun kopya = kalem.getUrun().clone();
            kalemEkle(new SepetKalemi(kopya, kalem.getAdet()));
        }
    }

    // Kalemi, ürünün satıcısına ait alt siparişe koyar; o satıcının alt siparişi yoksa oluşturur.
    // Hem sepetten sipariş oluştururken hem de dosyadan okurken kullanılır.
    public void kalemEkle(SepetKalemi kalem) {
        Satici satici = kalem.getUrun().getSatici();
        AltSiparis alt = altSiparisBul(satici);
        if (alt == null) {
            alt = new AltSiparis(this, satici);
            altSiparisler.add(alt);
        }
        alt.kalemEkle(kalem);
    }

    private AltSiparis altSiparisBul(Satici satici) {
        for (AltSiparis alt : altSiparisler) {
            if (alt.getSatici().equals(satici)) {
                return alt;
            }
        }
        return null;
    }

    public double toplamTutar() {
        double toplam = 0;
        for (AltSiparis alt : altSiparisler) {
            toplam = toplam + alt.toplamTutar();
        }
        return toplam;
    }

    public double toplamKomisyon() {
        double toplam = 0;
        for (AltSiparis alt : altSiparisler) {
            toplam = toplam + alt.komisyonTutari();
        }
        return toplam;
    }

    // KAVRAM: Calendar – get() ile tarihin parçalarını alıyoruz.
    // Dikkat: Calendar.MONTH 0'dan başlar (Ocak = 0), bu yüzden +1 ekliyoruz.
    public String tarihMetni() {
        return String.format("%02d.%02d.%d %02d:%02d",
                tarih.get(Calendar.DAY_OF_MONTH),
                tarih.get(Calendar.MONTH) + 1,
                tarih.get(Calendar.YEAR),
                tarih.get(Calendar.HOUR_OF_DAY),
                tarih.get(Calendar.MINUTE));
    }

    public int getId() {
        return id;
    }

    public Musteri getMusteri() {
        return musteri;
    }

    public GregorianCalendar getTarih() {
        return tarih;
    }

    public String getKargoTakipNo() {
        return kargoTakipNo;
    }

    public ArrayList<AltSiparis> getAltSiparisler() {
        return altSiparisler;
    }

    // ---------------- TableView için getter'lar ----------------
    public String getTarihMetni() {
        return tarihMetni();
    }

    public String getMusteriAdi() {
        return musteri.getAd();
    }

    public String getToplamMetni() {
        return String.format("%.2f TL", toplamTutar());
    }

    public String getKomisyonMetni() {
        return String.format("%.2f TL", toplamKomisyon());
    }

    // Siparişteki mağazalar, ör: "TeknoDünya, ModaButik"
    public String getMagazalarMetni() {
        String sonuc = "";
        for (AltSiparis alt : altSiparisler) {
            if (!sonuc.isEmpty()) {
                sonuc += ", ";
            }
            sonuc += alt.getSatici().getMagazaAdi();
        }
        return sonuc;
    }

    @Override
    public String toString() {
        String sonuc = "Sipariş #" + id + " | " + tarihMetni() + " | Müşteri: " + musteri.getAd()
                + " | Kargo takip: " + kargoTakipNo + "\n";
        for (AltSiparis alt : altSiparisler) {
            sonuc += alt + "\n";
        }
        sonuc += String.format("  TOPLAM ÖDENEN: %.2f TL", toplamTutar());
        return sonuc;
    }

    // Siparişin başlık satırı: SIPARIS;id;musteriId;tarih(milisaniye);takipNo
    // Siparişin kalemleri bu satırın altına "KALEM;..." satırları olarak DosyaIslemleri'nde yazılır.
    // getTimeInMillis(): tarihi 1 Ocak 1970'ten bu yana geçen milisaniye olarak verir (tek bir sayı,
    // dosyaya yazıp okuması kolay).
    @Override
    public String dosyaSatiriOlustur() {
        return "SIPARIS" + AYIRAC + id + AYIRAC + musteri.getId() + AYIRAC
                + tarih.getTimeInMillis() + AYIRAC + kargoTakipNo;
    }
}
