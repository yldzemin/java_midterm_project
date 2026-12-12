package eticaret.model;

// KAVRAM: Kalıtım – KitapUrunu Urun'dan türer ama Indirimli arayüzünü UYGULAMAZ.
// Bu yüzden "kitap instanceof Indirimli" false döner; kitaplara indirim butonu çıkmaz.
public class KitapUrunu extends Urun {

    public static final double KARGO_UCRETI = 15;

    private String yazar;

    public KitapUrunu(String ad, double fiyat, int stok, Satici satici, String yazar) {
        super(ad, fiyat, stok, satici);
        this.kategori = "Kitap";
        this.yazar = yazar;
    }

    // Dosyadan okurken kullanılır.
    public KitapUrunu(int id, String ad, double fiyat, int stok, Satici satici, String yazar) {
        super(id, ad, fiyat, stok, satici);
        this.kategori = "Kitap";
        this.yazar = yazar;
    }

    // KAVRAM: Polymorphism – kitapta kargo sabit 15 TL.
    @Override
    public double kargoUcretiHesapla() {
        return KARGO_UCRETI;
    }

    public String getYazar() {
        return yazar;
    }

    public void setYazar(String yazar) {
        this.yazar = yazar;
    }

    @Override
    public String toString() {
        return super.toString() + " | Yazar: " + yazar;
    }

    @Override
    public String dosyaSatiriOlustur() {
        return super.dosyaSatiriOlustur() + AYIRAC + yazar;
    }
}
