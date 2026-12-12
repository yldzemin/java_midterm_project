package eticaret.model;

import eticaret.arayuzler.Kaydedilebilir;
import eticaret.istisnalar.StokYetersizException;

// KAVRAM: abstract sınıf + birden fazla arayüz – Urun soyuttur ("new Urun()" yazılamaz) ve
// aynı anda 3 arayüzü uygular: Comparable<Urun> (sıralama), Cloneable (kopyalama), Kaydedilebilir (dosya).
public abstract class Urun implements Comparable<Urun>, Cloneable, Kaydedilebilir {

    // KAVRAM: static – tüm ürünlerin paylaştığı ID sayacı.
    private static int sonId = 0;

    // KAVRAM: Kapsülleme – private alanlar.
    private final int id;
    private String ad;
    private double fiyat;
    private int stok;
    private Satici satici;

    // KAVRAM: protected – alt sınıflar (ElektronikUrun, GiyimUrunu, KitapUrunu) bu alana
    // doğrudan erişebilir, ama başka paketlerdeki sıradan sınıflar erişemez.
    // Her alt sınıf kendi constructor'ında kategoriyi kendisi yazar.
    protected String kategori;

    protected Urun(String ad, double fiyat, int stok, Satici satici) {
        sonId++;
        this.id = sonId;
        this.setAd(ad);
        this.setFiyat(fiyat);
        this.setStok(stok);
        this.satici = satici;
    }

    // KAVRAM: Constructor overloading – dosyadan okurken ID korunur.
    protected Urun(int id, String ad, double fiyat, int stok, Satici satici) {
        this.id = id;
        if (id > sonId) {
            sonId = id;
        }
        this.setAd(ad);
        this.setFiyat(fiyat);
        this.setStok(stok);
        this.satici = satici;
    }

    // KAVRAM: abstract metot + Polymorphism – her ürün türü kargo ücretini FARKLI hesaplar.
    // Urun tipinde bir değişken üzerinden çağrıldığında, nesnenin gerçek türündeki metot çalışır.
    public abstract double kargoUcretiHesapla();

    // ---------------- Stok işlemleri ----------------

    // KAVRAM: throws – istenen adet stoktan fazlaysa checked istisna fırlatır.
    public void stokKontrol(int istenenAdet) throws StokYetersizException {
        if (istenenAdet > stok) {
            throw new StokYetersizException("'" + ad + "' için stok yetersiz! İstenen: "
                    + istenenAdet + ", stokta: " + stok);
        }
    }

    public void stokDusur(int adet) throws StokYetersizException {
        stokKontrol(adet);
        stok = stok - adet;
    }

    // ---------------- Comparable ----------------

    // KAVRAM: Comparable / compareTo – iki ürünü FİYATA göre karşılaştırır.
    // Kural: this küçükse NEGATİF, eşitse 0, this büyükse POZİTİF sayı döndürülür.
    // Collections.sort(liste) bu metodu kullanarak listeyi ucuzdan pahalıya sıralar.
    @Override
    public int compareTo(Urun diger) {
        if (this.fiyat < diger.fiyat) {
            return -1;
        } else if (this.fiyat > diger.fiyat) {
            return 1;
        }
        return 0;
    }

    // ---------------- Cloneable ----------------

    // KAVRAM: Cloneable / clone() – ürünün bir kopyasını oluşturur.
    // Sipariş verilirken ürünün o anki hali (fiyatı) kopyalanıp siparişte saklanır;
    // böylece satıcı sonradan fiyatı değiştirse bile eski siparişteki fiyat değişmez.
    //
    // SIĞ KOPYA (shallow copy): super.clone() alanları birebir kopyalar.
    //  - int, double gibi ilkel alanlar (fiyat, stok) gerçekten kopyalanır → bağımsızdır.
    //  - Nesne alanları (satici) için sadece REFERANS kopyalanır → orijinal ve kopya AYNI
    //    Satici nesnesini gösterir. Burada bu bilerek istenen bir şey: siparişteki ürünün
    //    satıcısı, gerçek satıcının kendisi olmalı (ayrı bir satıcı kopyası olmamalı).
    // DERİN KOPYA (deep copy) olsaydı satici nesnesi de clone'lanıp ayrı bir Satici oluşturulurdu.
    //
    // Dönüş tipi Object yerine Urun yazılabilir (alt sınıf dönüş tipi – covariant return).
    @Override
    public Urun clone() {
        try {
            // super.clone() Object tipinde döner, Urun'a downcast ediyoruz.
            return (Urun) super.clone();
        } catch (CloneNotSupportedException e) {
            // Urun Cloneable uyguladığı için bu hata hiç oluşmaz; yine de Java yakalamamızı istiyor (checked).
            return null;
        }
    }

    // ---------------- Getter / Setter ----------------

    public final int getId() {
        return id;
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        if (ad == null || ad.trim().isEmpty()) {
            throw new IllegalArgumentException("Ürün adı boş olamaz!");
        }
        this.ad = ad.trim();
    }

    public double getFiyat() {
        return fiyat;
    }

    // KAVRAM: Kapsülleme – negatif fiyat girilmesini setter engeller.
    public void setFiyat(double fiyat) {
        if (fiyat <= 0) {
            throw new IllegalArgumentException("Fiyat pozitif olmalı! Girilen: " + fiyat);
        }
        this.fiyat = fiyat;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok negatif olamaz!");
        }
        this.stok = stok;
    }

    public Satici getSatici() {
        return satici;
    }

    public void setSatici(Satici satici) {
        this.satici = satici;
    }

    public String getKategori() {
        return kategori;
    }

    // ---------------- TableView için ----------------
    // Tabloda PropertyValueFactory("magazaAdi") yazınca JavaFX getMagazaAdi() metodunu çağırır.
    public String getMagazaAdi() {
        if (satici == null) {
            return "-";
        }
        return satici.getMagazaAdi();
    }

    // KAVRAM: Polymorphism – tablo her satırda bunu çağırır; ürünün türüne göre farklı sonuç gelir.
    public double getKargoUcreti() {
        return kargoUcretiHesapla();
    }

    // ---------------- Object metotları ----------------

    @Override
    public String toString() {
        String magaza = (satici == null) ? "-" : satici.getMagazaAdi();
        return String.format("#%d %s - %.2f TL (stok: %d) [%s, %s]", id, ad, fiyat, stok, kategori, magaza);
    }

    // KAVRAM: equals() override – ID'leri aynı olan iki ürün aynı üründür.
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Urun)) {
            return false;
        }
        Urun diger = (Urun) obj;
        return this.id == diger.id;
    }

    // equals() ile birlikte override edilmesi Java kuralıdır (bkz. Kullanici.hashCode açıklaması).
    @Override
    public int hashCode() {
        return id;
    }

    // Dosya satırı: KATEGORI;id;ad;fiyat;stok;saticiId  (alt sınıflar sonuna kendi alanını ekler)
    @Override
    public String dosyaSatiriOlustur() {
        int saticiId = (satici == null) ? 0 : satici.getId();
        return kategori + AYIRAC + id + AYIRAC + ad + AYIRAC + fiyat + AYIRAC + stok + AYIRAC + saticiId;
    }
}
