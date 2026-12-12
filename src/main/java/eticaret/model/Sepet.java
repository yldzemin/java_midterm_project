package eticaret.model;

import java.util.ArrayList;

import eticaret.istisnalar.StokYetersizException;

// Müşterinin sepeti. Sepette FARKLI satıcıların ürünleri bir arada olabilir.
public class Sepet {

    // KAVRAM: ArrayList – sepet kalemlerini tutan dinamik liste.
    private ArrayList<SepetKalemi> kalemler;

    public Sepet() {
        kalemler = new ArrayList<SepetKalemi>();
    }

    // KAVRAM: Method overloading – aynı isimde iki metot:
    //   sepeteEkle(urun)        → 1 adet ekler
    //   sepeteEkle(urun, adet)  → istenen adet kadar ekler
    public void sepeteEkle(Urun urun) throws StokYetersizException {
        sepeteEkle(urun, 1);
    }

    public void sepeteEkle(Urun urun, int adet) throws StokYetersizException {
        if (adet <= 0) {
            throw new IllegalArgumentException("Adet en az 1 olmalı!");
        }
        SepetKalemi mevcut = kalemBul(urun);
        int sepettekiAdet = (mevcut == null) ? 0 : mevcut.getAdet();

        // Sepetteki + yeni eklenen adet stoktan fazla olamaz. Fazlaysa istisna yukarı fırlar
        // (bu metot yakalamıyor, "throws" ile çağırana devrediyor).
        urun.stokKontrol(sepettekiAdet + adet);

        if (mevcut == null) {
            kalemler.add(new SepetKalemi(urun, adet));
        } else {
            mevcut.adetArtir(adet);
        }
    }

    public void sepettenCikar(Urun urun) {
        SepetKalemi kalem = kalemBul(urun);
        if (kalem != null) {
            kalemler.remove(kalem);
        }
    }

    // Ürün sepette varsa o kalemi döndürür, yoksa null.
    private SepetKalemi kalemBul(Urun urun) {
        for (SepetKalemi kalem : kalemler) {
            // equals() Urun'da ID'ye göre override edildi.
            if (kalem.getUrun().equals(urun)) {
                return kalem;
            }
        }
        return null;
    }

    public double urunToplami() {
        double toplam = 0;
        for (SepetKalemi kalem : kalemler) {
            toplam = toplam + kalem.urunTutari();
        }
        return toplam;
    }

    public double kargoToplami() {
        double toplam = 0;
        for (SepetKalemi kalem : kalemler) {
            toplam = toplam + kalem.kargoTutari();
        }
        return toplam;
    }

    public double genelToplam() {
        return urunToplami() + kargoToplami();
    }

    public boolean bosMu() {
        return kalemler.isEmpty();
    }

    public void bosalt() {
        kalemler.clear();
    }

    public ArrayList<SepetKalemi> getKalemler() {
        return kalemler;
    }

    @Override
    public String toString() {
        String sonuc = "Sepet (" + kalemler.size() + " kalem):\n";
        for (SepetKalemi kalem : kalemler) {
            sonuc += "  " + kalem + "  [" + kalem.getUrun().getSatici().getMagazaAdi() + "]\n";
        }
        sonuc += String.format("  GENEL TOPLAM: %.2f TL", genelToplam());
        return sonuc;
    }
}
