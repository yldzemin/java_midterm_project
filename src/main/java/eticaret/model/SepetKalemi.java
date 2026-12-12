package eticaret.model;

// Sepetteki bir satır: hangi üründen kaç adet.
// Siparişte de aynı sınıf kullanılır; siparişteki kalemde ürünün KOPYASI (clone) durur.
public class SepetKalemi {

    private Urun urun;
    private int adet;

    public SepetKalemi(Urun urun, int adet) {
        this.urun = urun;
        this.adet = adet;
    }

    // Ürünlerin toplam fiyatı (kargo hariç).
    public double urunTutari() {
        return urun.getFiyat() * adet;
    }

    // KAVRAM: Polymorphism – urun'un gerçek türü ne ise (Elektronik/Giyim/Kitap) onun
    // kargoUcretiHesapla() metodu çalışır. Kargo her kalem için bir kere alınır.
    public double kargoTutari() {
        return urun.kargoUcretiHesapla();
    }

    public double toplamTutar() {
        return urunTutari() + kargoTutari();
    }

    public void adetArtir(int eklenecek) {
        adet = adet + eklenecek;
    }

    public Urun getUrun() {
        return urun;
    }

    public int getAdet() {
        return adet;
    }

    // ---------------- TableView için getter'lar ----------------
    public String getUrunAdi() {
        return urun.getAd();
    }

    public String getMagazaAdi() {
        return urun.getMagazaAdi();
    }

    public double getBirimFiyat() {
        return urun.getFiyat();
    }

    public double getKargo() {
        return kargoTutari();
    }

    public String getToplamMetni() {
        return String.format("%.2f TL", toplamTutar());
    }

    @Override
    public String toString() {
        return String.format("%d x %s (%.2f TL) + kargo %.2f TL = %.2f TL",
                adet, urun.getAd(), urun.getFiyat(), kargoTutari(), toplamTutar());
    }
}
