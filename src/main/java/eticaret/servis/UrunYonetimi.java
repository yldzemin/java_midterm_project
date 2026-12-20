package eticaret.servis;

import java.util.ArrayList;
import java.util.Collections;

import eticaret.model.Satici;
import eticaret.model.Urun;

// Platformdaki tüm ürünleri tutar; ekleme, silme, güncelleme, arama ve sıralama yapar.
public class UrunYonetimi {

    // KAVRAM: Dizi + final sabit – kategori isimleri (ekranlarda ComboBox'ı doldurmak için).
    public static final String[] KATEGORILER = {"Elektronik", "Giyim", "Kitap"};

    // Tüm satıcıların ürünleri tek listede. Her ürün ayrıca kendi satıcısının listesinde de durur.
    private ArrayList<Urun> urunler;

    public UrunYonetimi(ArrayList<Urun> urunler) {
        this.urunler = urunler;
    }

    // ---------------- Ekleme / silme / güncelleme ----------------

    // Ürün hem genel listeye hem de satıcının kendi listesine eklenir.
    public void urunEkle(Urun urun) {
        urunler.add(urun);
        urun.getSatici().urunEkle(urun);
    }

    // Silinen ürün eski siparişlerde görünmeye devam eder, çünkü siparişlerde ürünün kopyası (clone) var.
    public void urunSil(Urun urun) {
        urunler.remove(urun);
        urun.getSatici().urunSil(urun);
    }

    // Setter'lar hatalı değerde (ör. negatif fiyat) IllegalArgumentException fırlatır.
    public void urunGuncelle(Urun urun, String yeniAd, double yeniFiyat, int yeniStok) {
        urun.setAd(yeniAd);
        urun.setFiyat(yeniFiyat);
        urun.setStok(yeniStok);
    }

    public void stokGuncelle(Urun urun, int yeniStok) {
        urun.setStok(yeniStok);
    }

    public Urun idIleBul(int id) {
        for (Urun u : urunler) {
            if (u.getId() == id) {
                return u;
            }
        }
        return null;
    }

    // ---------------- Listeleme ----------------

    public ArrayList<Urun> tumUrunler() {
        return urunler;
    }

    // Müşterinin göreceği ürünler: sadece ONAYLI satıcıların ürünleri.
    public ArrayList<Urun> satistakiUrunler() {
        ArrayList<Urun> sonuc = new ArrayList<Urun>();
        for (Urun u : urunler) {
            if (u.getSatici().onayliMi()) {
                sonuc.add(u);
            }
        }
        return sonuc;
    }

    public ArrayList<Urun> saticininUrunleri(Satici satici) {
        return satici.getUrunler();
    }

    // ---------------- Arama: METHOD OVERLOADING ----------------
    // KAVRAM: Method overloading – üç metodun da adı "urunAra", ama parametreleri farklı.
    // Java hangi metodun çalışacağına, çağrılırken verilen parametrelerin türüne ve sayısına bakarak karar verir.

    // 1) Kelime ile arama: ürün adında VEYA kategorisinde geçiyorsa bulunur (büyük/küçük harf fark etmez).
    public ArrayList<Urun> urunAra(String kelime) {
        ArrayList<Urun> sonuc = new ArrayList<Urun>();
        String aranan = kucukHarfYap(kelime.trim());
        for (Urun u : satistakiUrunler()) {
            boolean adindaVar = kucukHarfYap(u.getAd()).contains(aranan);
            boolean kategorisindeVar = kucukHarfYap(u.getKategori()).contains(aranan);
            if (adindaVar || kategorisindeVar) {
                sonuc.add(u);
            }
        }
        return sonuc;
    }

    // Aramada büyük/küçük harf farkını kaldırır. toLowerCase(), I ve İ harflerini bilgisayarın diline göre
    // farklı çevirir; bu yüzden önce İ, I ve ı harflerinin hepsini i yapıyoruz.
    // Ör: "KİTAP", "KITAP" ve "Kitap" → "kitap"
    private String kucukHarfYap(String metin) {
        return metin.replace('İ', 'i').replace('I', 'i').replace('ı', 'i').toLowerCase();
    }

    // 2) Fiyat aralığı ile arama: minFiyat <= fiyat <= maxFiyat
    public ArrayList<Urun> urunAra(double minFiyat, double maxFiyat) {
        ArrayList<Urun> sonuc = new ArrayList<Urun>();
        for (Urun u : satistakiUrunler()) {
            if (u.getFiyat() >= minFiyat && u.getFiyat() <= maxFiyat) {
                sonuc.add(u);
            }
        }
        return sonuc;
    }

    // 3) Kategori + en yüksek fiyat ile arama. Ör: urunAra("Kitap", 200) → 200 TL'ye kadar kitaplar
    public ArrayList<Urun> urunAra(String kategori, double maxFiyat) {
        ArrayList<Urun> sonuc = new ArrayList<Urun>();
        for (Urun u : satistakiUrunler()) {
            if (u.getKategori().equalsIgnoreCase(kategori) && u.getFiyat() <= maxFiyat) {
                sonuc.add(u);
            }
        }
        return sonuc;
    }

    // ---------------- Sıralama ----------------

    // KAVRAM: Comparable – Collections.sort(liste), listedeki ürünleri ikişer ikişer karşılaştırırken
    // Urun sınıfında yazdığımız compareTo() metodunu çağırır. compareTo fiyata göre yazıldığı için
    // liste ucuzdan pahalıya sıralanır. Collections.reverse(liste) ise listeyi ters çevirir:
    // artan sıralı listeyi ters çevirince pahalıdan ucuza (azalan) sıralanmış olur.
    public void fiyataGoreSirala(ArrayList<Urun> liste, boolean artan) {
        Collections.sort(liste);
        if (!artan) {
            Collections.reverse(liste);
        }
    }
}
