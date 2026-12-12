package eticaret.servis;

import java.util.ArrayList;

import eticaret.dosya.DosyaIslemleri;
import eticaret.model.Kullanici;
import eticaret.model.Siparis;
import eticaret.model.Urun;

// Üç servisi ve dosya işlemlerini bir arada tutar.
// Uygulama açılınca verileri dosyalardan yükler; bir değişiklik olunca verileriKaydet() çağrılır.
// (Aşama 3'te Main sınıfı bu sınıftan tek bir nesneyi static alanda tutacak, tüm ekranlar onu kullanacak.)
public class EticaretSistemi {

    private DosyaIslemleri dosya;
    private KullaniciYonetimi kullaniciYonetimi;
    private UrunYonetimi urunYonetimi;
    private SiparisYonetimi siparisYonetimi;

    // KAVRAM: Constructor overloading + this(...) – klasör verilmezse "veriler" klasörü kullanılır.
    public EticaretSistemi() {
        this("veriler");
    }

    // Testlerde gerçek verilere dokunmamak için farklı bir klasör verilebilir.
    public EticaretSistemi(String klasorYolu) {
        dosya = new DosyaIslemleri(klasorYolu);
        verileriYukle();
    }

    // Sıra önemli: ürünler satıcılara, siparişler müşteri ve satıcılara bağlanacağı için
    // önce kullanıcılar okunur.
    private void verileriYukle() {
        ArrayList<Kullanici> kullanicilar = dosya.kullanicilariOku();
        ArrayList<Urun> urunler = dosya.urunleriOku(kullanicilar);
        ArrayList<Siparis> siparisler = dosya.siparisleriOku(kullanicilar);

        kullaniciYonetimi = new KullaniciYonetimi(kullanicilar);
        urunYonetimi = new UrunYonetimi(urunler);
        siparisYonetimi = new SiparisYonetimi(siparisler);

        // İlk açılış: hiç kullanıcı yoksa örnek veriler oluşturulup dosyaya yazılır.
        if (kullanicilar.isEmpty()) {
            OrnekVeri.olustur(this);
            verileriKaydet();
        }
    }

    public void verileriKaydet() {
        dosya.kullanicilariKaydet(kullaniciYonetimi.tumKullanicilar());
        dosya.urunleriKaydet(urunYonetimi.tumUrunler());
        dosya.siparisleriKaydet(siparisYonetimi.tumSiparisler());
    }

    public KullaniciYonetimi getKullaniciYonetimi() {
        return kullaniciYonetimi;
    }

    public UrunYonetimi getUrunYonetimi() {
        return urunYonetimi;
    }

    public SiparisYonetimi getSiparisYonetimi() {
        return siparisYonetimi;
    }
}
