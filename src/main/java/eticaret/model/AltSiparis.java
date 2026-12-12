package eticaret.model;

import java.util.ArrayList;

import eticaret.arayuzler.Raporlanabilir;

// Çok satıcılı yapının kalbi: bir sipariş, satıcılara göre alt siparişlere bölünür.
// Her satıcı SADECE kendi AltSiparis'lerini görür.
public class AltSiparis {

    private Siparis anaSiparis;   // Hangi siparişin parçası (tarih, müşteri bilgisi için)
    private Satici satici;
    private ArrayList<SepetKalemi> kalemler;

    public AltSiparis(Siparis anaSiparis, Satici satici) {
        this.anaSiparis = anaSiparis;
        this.satici = satici;
        this.kalemler = new ArrayList<SepetKalemi>();
    }

    public void kalemEkle(SepetKalemi kalem) {
        kalemler.add(kalem);
    }

    public double urunTutari() {
        double toplam = 0;
        for (SepetKalemi kalem : kalemler) {
            toplam = toplam + kalem.urunTutari();
        }
        return toplam;
    }

    public double kargoTutari() {
        double toplam = 0;
        for (SepetKalemi kalem : kalemler) {
            toplam = toplam + kalem.kargoTutari();
        }
        return toplam;
    }

    // Müşterinin bu satıcı için ödediği tutar (ürün + kargo).
    public double toplamTutar() {
        return urunTutari() + kargoTutari();
    }

    // Platform komisyonu sadece ürün tutarından alınır (kargo satıcıya kalır).
    // KAVRAM: Arayüz sabiti – Raporlanabilir.KOMISYON_ORANI (public static final).
    public double komisyonTutari() {
        return urunTutari() * Raporlanabilir.KOMISYON_ORANI;
    }

    public double saticiKazanci() {
        return toplamTutar() - komisyonTutari();
    }

    public Siparis getAnaSiparis() {
        return anaSiparis;
    }

    public Satici getSatici() {
        return satici;
    }

    public ArrayList<SepetKalemi> getKalemler() {
        return kalemler;
    }

    // ---------------- TableView için getter'lar ----------------
    public int getSiparisNo() {
        return anaSiparis.getId();
    }

    public String getTarihMetni() {
        return anaSiparis.tarihMetni();
    }

    public String getMusteriAdi() {
        return anaSiparis.getMusteri().getAd();
    }

    // Ör: "1 x Akıllı Telefon, 2 x Kulaklık"
    public String getUrunlerMetni() {
        String sonuc = "";
        for (SepetKalemi kalem : kalemler) {
            if (!sonuc.isEmpty()) {
                sonuc += ", ";
            }
            sonuc += kalem.getAdet() + " x " + kalem.getUrun().getAd();
        }
        return sonuc;
    }

    public String getToplamMetni() {
        return String.format("%.2f TL", toplamTutar());
    }

    public String getKomisyonMetni() {
        return String.format("%.2f TL", komisyonTutari());
    }

    public String getKazancMetni() {
        return String.format("%.2f TL", saticiKazanci());
    }

    @Override
    public String toString() {
        String sonuc = "  -> Alt sipariş [" + satici.getMagazaAdi() + "]\n";
        for (SepetKalemi kalem : kalemler) {
            sonuc += "       " + kalem + "\n";
        }
        sonuc += String.format("       Ara toplam: %.2f TL | Komisyon: %.2f TL | Satıcıya kalan: %.2f TL",
                toplamTutar(), komisyonTutari(), saticiKazanci());
        return sonuc;
    }
}
