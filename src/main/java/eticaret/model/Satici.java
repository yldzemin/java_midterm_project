package eticaret.model;

import java.util.ArrayList;

import eticaret.arayuzler.Raporlanabilir;
import eticaret.istisnalar.SaticiOnaylanmamisException;

// KAVRAM: extends + implements aynı anda – Satici, Kullanici'dan türer VE Raporlanabilir arayüzünü uygular.
public class Satici extends Kullanici implements Raporlanabilir {

    // KAVRAM: static final sabitler – satıcının onay durumları.
    // (Derste enum görmediğimiz için durumları sabit String'lerle tutuyoruz.)
    public static final String BEKLIYOR = "BEKLIYOR";
    public static final String ONAYLANDI = "ONAYLANDI";
    public static final String REDDEDILDI = "REDDEDILDI";

    private String magazaAdi;
    private String onayDurumu;
    // KAVRAM: ArrayList<Urun> – içinde ElektronikUrun, GiyimUrunu, KitapUrunu birlikte durabilir (polymorphism).
    private ArrayList<Urun> urunler;
    // Bu satıcıya düşen alt siparişler (her satıcı sadece kendi kısmını görür).
    private ArrayList<AltSiparis> gelenSiparisler;

    // Yeni kayıt olan satıcı admin onayı BEKLER.
    public Satici(String ad, String email, String sifre, String magazaAdi) {
        super(ad, email, sifre);
        this.magazaAdi = magazaAdi;
        this.onayDurumu = BEKLIYOR;
        this.urunler = new ArrayList<Urun>();
        this.gelenSiparisler = new ArrayList<AltSiparis>();
    }

    // Dosyadan okurken kullanılır (ID ve onay durumu korunur).
    public Satici(int id, String ad, String email, String sifre, String magazaAdi, String onayDurumu) {
        super(id, ad, email, sifre);
        this.magazaAdi = magazaAdi;
        this.onayDurumu = onayDurumu;
        this.urunler = new ArrayList<Urun>();
        this.gelenSiparisler = new ArrayList<AltSiparis>();
    }

    @Override
    public String rolGetir() {
        return "SATICI";
    }

    // Onaylanmamış satıcı giriş yapamaz.
    public void onayKontrol() throws SaticiOnaylanmamisException {
        if (onayDurumu.equals(BEKLIYOR)) {
            throw new SaticiOnaylanmamisException("Mağazanız henüz admin tarafından onaylanmadı.");
        }
        if (onayDurumu.equals(REDDEDILDI)) {
            throw new SaticiOnaylanmamisException("Mağaza başvurunuz reddedildi.");
        }
    }

    public void onayla() {
        onayDurumu = ONAYLANDI;
    }

    public void reddet() {
        onayDurumu = REDDEDILDI;
    }

    public boolean onayliMi() {
        return onayDurumu.equals(ONAYLANDI);
    }

    // ---------------- Ürün işlemleri ----------------

    public void urunEkle(Urun urun) {
        // contains() içeride equals() kullanır; Urun'da equals'ı ID'ye göre override ettik.
        if (!urunler.contains(urun)) {
            urunler.add(urun);
        }
    }

    public void urunSil(Urun urun) {
        urunler.remove(urun);
    }

    public void altSiparisEkle(AltSiparis altSiparis) {
        gelenSiparisler.add(altSiparis);
    }

    // ---------------- Rapor hesapları ----------------

    // Ciro: müşterilerin bu satıcıya ödediği toplam (ürün + kargo).
    public double toplamCiro() {
        double toplam = 0;
        for (AltSiparis alt : gelenSiparisler) {
            toplam = toplam + alt.toplamTutar();
        }
        return toplam;
    }

    public double toplamKomisyon() {
        double toplam = 0;
        for (AltSiparis alt : gelenSiparisler) {
            toplam = toplam + alt.komisyonTutari();
        }
        return toplam;
    }

    public double netKazanc() {
        return toplamCiro() - toplamKomisyon();
    }

    // KAVRAM: Interface metodunu uygulama – Raporlanabilir.raporOlustur()
    @Override
    public String raporOlustur() {
        // KOMISYON_ORANI arayüzden gelen sabit; Satici bu arayüzü uyguladığı için doğrudan kullanabilir.
        int yuzde = (int) (KOMISYON_ORANI * 100);
        String rapor = "=== Satış Raporu: " + magazaAdi + " ===\n";
        rapor += "Gelen sipariş sayısı : " + gelenSiparisler.size() + "\n";
        rapor += String.format("Toplam ciro          : %.2f TL%n", toplamCiro());
        rapor += String.format("Komisyon (%%%d)       : %.2f TL%n", yuzde, toplamKomisyon());
        rapor += String.format("Net kazanç           : %.2f TL", netKazanc());
        return rapor;
    }

    // ---------------- Getter / Setter ----------------

    public String getMagazaAdi() {
        return magazaAdi;
    }

    public void setMagazaAdi(String magazaAdi) {
        this.magazaAdi = magazaAdi;
    }

    public String getOnayDurumu() {
        return onayDurumu;
    }

    public ArrayList<Urun> getUrunler() {
        return urunler;
    }

    public ArrayList<AltSiparis> getGelenSiparisler() {
        return gelenSiparisler;
    }

    @Override
    public String toString() {
        return super.toString() + " | Mağaza: " + magazaAdi + " [" + onayDurumu + "]";
    }

    // Dosya satırı: SATICI;id;ad;email;sifre;magazaAdi;onayDurumu
    @Override
    public String dosyaSatiriOlustur() {
        return super.dosyaSatiriOlustur() + AYIRAC + magazaAdi + AYIRAC + onayDurumu;
    }
}
