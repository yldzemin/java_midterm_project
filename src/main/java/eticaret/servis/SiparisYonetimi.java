package eticaret.servis;

import java.util.ArrayList;

import eticaret.arayuzler.Raporlanabilir;
import eticaret.istisnalar.StokYetersizException;
import eticaret.istisnalar.YetersizBakiyeException;
import eticaret.model.AltSiparis;
import eticaret.model.Musteri;
import eticaret.model.Sepet;
import eticaret.model.SepetKalemi;
import eticaret.model.Siparis;

// Sipariş verme kurallarını uygular ve platformun komisyon raporunu üretir.
// KAVRAM: Interface – SiparisYonetimi de Raporlanabilir'dir (Satici gibi), ama raporu farklıdır.
public class SiparisYonetimi implements Raporlanabilir {

    private ArrayList<Siparis> siparisler;

    public SiparisYonetimi(ArrayList<Siparis> siparisler) {
        this.siparisler = siparisler;
    }

    // ---------------- Sipariş verme ----------------

    // Adımlar: 1) sepet boş mu  2) ödemeyi al  3) stokları düş  4) siparişi oluştur ve dağıt
    // KAVRAM: throws – iki farklı checked istisna çağırana (Controller'a) iletilir.
    public Siparis siparisVer(Musteri musteri) throws StokYetersizException, YetersizBakiyeException {
        Sepet sepet = musteri.getSepet();
        if (sepet.bosMu()) {
            throw new IllegalArgumentException("Sepetiniz boş!");
        }

        double tutar = sepet.genelToplam();
        // Bakiye yetmezse YetersizBakiyeException buradan fırlar ve metot burada biter.
        musteri.bakiyedenDus(tutar);

        try {
            stoklariDusur(sepet);
        } catch (StokYetersizException e) {
            // Ödeme alındı ama bu arada stok tükenmiş (ör. başka müşteri son ürünü aldı).
            // Önce müşterinin parasını iade ediyoruz, sonra hatayı yukarıya bildiriyoruz.
            musteri.bakiyeYukle(tutar);
            // KAVRAM: İstisnayı yeniden fırlatma (rethrow) – yakaladığımız istisnayı
            // gerekli temizliği yaptıktan sonra aynen tekrar fırlatıyoruz.
            throw e;
        }

        Siparis siparis = new Siparis(musteri, sepet);
        siparisiKaydet(siparis);
        sepet.bosalt();
        return siparis;
    }

    // Önce TÜM kalemlerin stoğu kontrol edilir, hepsi yeterliyse stoklar düşülür.
    // (Böylece yarısı düşülüp yarısında hata çıkma durumu olmaz.)
    private void stoklariDusur(Sepet sepet) throws StokYetersizException {
        for (SepetKalemi kalem : sepet.getKalemler()) {
            kalem.getUrun().stokKontrol(kalem.getAdet());
        }
        for (SepetKalemi kalem : sepet.getKalemler()) {
            kalem.getUrun().stokDusur(kalem.getAdet());
        }
    }

    // Sipariş genel listeye, müşterinin geçmişine ve her satıcının kendi listesine eklenir.
    private void siparisiKaydet(Siparis siparis) {
        siparisler.add(siparis);
        siparis.getMusteri().siparisEkle(siparis);
        for (AltSiparis alt : siparis.getAltSiparisler()) {
            alt.getSatici().altSiparisEkle(alt);
        }
    }

    // ---------------- Listeleme ve rapor ----------------

    public ArrayList<Siparis> tumSiparisler() {
        return siparisler;
    }

    // Müşterilerin platforma ödediği toplam tutar.
    public double toplamCiro() {
        double toplam = 0;
        for (Siparis s : siparisler) {
            toplam = toplam + s.toplamTutar();
        }
        return toplam;
    }

    public double toplamKomisyonGeliri() {
        double toplam = 0;
        for (Siparis s : siparisler) {
            toplam = toplam + s.toplamKomisyon();
        }
        return toplam;
    }

    // KAVRAM: Interface metodunu uygulama – Satici'daki raporOlustur()'dan farklı olarak
    // tüm platformun raporunu üretir (aynı arayüz, farklı davranış).
    @Override
    public String raporOlustur() {
        int yuzde = (int) (KOMISYON_ORANI * 100);
        String rapor = "=== Platform Raporu ===\n";
        rapor += "Toplam sipariş sayısı : " + siparisler.size() + "\n";
        rapor += String.format("Toplam ciro           : %.2f TL%n", toplamCiro());
        rapor += String.format("Komisyon geliri (%%%d) : %.2f TL", yuzde, toplamKomisyonGeliri());
        return rapor;
    }
}
