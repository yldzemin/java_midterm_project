package eticaret.controller;

import eticaret.Main;
import eticaret.Oturum;
import eticaret.arayuzler.Indirimli;
import eticaret.model.AltSiparis;
import eticaret.model.ElektronikUrun;
import eticaret.model.GiyimUrunu;
import eticaret.model.KitapUrunu;
import eticaret.model.Satici;
import eticaret.model.Urun;
import eticaret.servis.UrunYonetimi;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class SaticiPanelController {

    @FXML
    private Label baslikEtiketi;
    @FXML
    private TableView<Urun> urunTablosu;
    @FXML
    private ComboBox<String> kategoriKutusu;
    @FXML
    private TextField adAlani;
    @FXML
    private TextField fiyatAlani;
    @FXML
    private TextField stokAlani;
    @FXML
    private Label ozelAlanEtiketi;
    @FXML
    private TextField ozelAlan;
    @FXML
    private TextField yeniStokAlani;
    @FXML
    private TextField indirimAlani;
    @FXML
    private TableView<AltSiparis> siparisTablosu;
    @FXML
    private TextArea raporAlani;

    private Satici satici;
    private UrunYonetimi urunYonetimi;

    // KAVRAM: İç sınıf (inner class) + olay dinleyici
    // Bu sınıf SaticiPanelController'ın İÇİNDE tanımlı, isimli bir sınıftır. İç sınıf olduğu için
    // dış sınıfın private alanlarına (adAlani, fiyatAlani...) doğrudan erişebilir.
    // Görevi: tabloda bir ürün seçilince (olay) formu o ürünün bilgileriyle doldurmak.
    // (SiparislerimController'daki ANONİM iç sınıfla karşılaştırın: orada sınıfın adı yok.)
    private class UrunSecimDinleyicisi implements ChangeListener<Urun> {
        @Override
        public void changed(ObservableValue<? extends Urun> gozlenen, Urun eskiSecim, Urun yeniSecim) {
            if (yeniSecim != null) {
                formuDoldur(yeniSecim);
            }
        }
    }

    @FXML
    private void initialize() {
        satici = (Satici) Oturum.getAktifKullanici();   // KAVRAM: Downcasting
        urunYonetimi = Main.sistem.getUrunYonetimi();
        baslikEtiketi.setText(satici.getMagazaAdi() + " – Satıcı Paneli (" + satici.getAd() + ")");

        for (String kategori : UrunYonetimi.KATEGORILER) {
            kategoriKutusu.getItems().add(kategori);
        }
        // İç sınıftan bir nesne oluşturup tabloya dinleyici olarak ekliyoruz.
        urunTablosu.getSelectionModel().selectedItemProperty().addListener(new UrunSecimDinleyicisi());

        urunTablosunuYenile();
        siparisTablosu.setItems(FXCollections.observableArrayList(satici.getGelenSiparisler()));
        raporAlani.setText(satici.raporOlustur());   // KAVRAM: Interface – Raporlanabilir.raporOlustur()
    }

    private void urunTablosunuYenile() {
        urunTablosu.setItems(FXCollections.observableArrayList(satici.getUrunler()));
        urunTablosu.refresh();
    }

    // ---------------- Form ----------------

    // Kategori değişince son kutunun etiketi değişir. KAVRAM: switch-case (String ile)
    @FXML
    private void kategoriDegisti() {
        String kategori = kategoriKutusu.getValue();
        if (kategori == null) {
            return;
        }
        switch (kategori) {
            case "Elektronik":
                ozelAlanEtiketi.setText("Garanti süresi (ay):");
                break;
            case "Giyim":
                ozelAlanEtiketi.setText("Beden (S, M, L...):");
                break;
            case "Kitap":
                ozelAlanEtiketi.setText("Yazar:");
                break;
        }
        ozelAlan.setPromptText(ozelAlanEtiketi.getText());
    }

    private void formuDoldur(Urun urun) {
        kategoriKutusu.setValue(urun.getKategori());
        kategoriKutusu.setDisable(true);   // var olan ürünün kategorisi değiştirilemez
        adAlani.setText(urun.getAd());
        fiyatAlani.setText(String.valueOf(urun.getFiyat()));
        stokAlani.setText(String.valueOf(urun.getStok()));
        ozelAlan.setText(ozelBilgiyiGetir(urun));
    }

    // KAVRAM: instanceof + downcasting – her türün özel alanı farklı olduğu için gerçek türe çeviriyoruz.
    private String ozelBilgiyiGetir(Urun urun) {
        if (urun instanceof ElektronikUrun) {
            return String.valueOf(((ElektronikUrun) urun).getGarantiSuresiAy());
        } else if (urun instanceof GiyimUrunu) {
            return ((GiyimUrunu) urun).getBeden();
        } else if (urun instanceof KitapUrunu) {
            return ((KitapUrunu) urun).getYazar();
        }
        return "";
    }

    @FXML
    private void formuTemizle() {
        urunTablosu.getSelectionModel().clearSelection();
        kategoriKutusu.setDisable(false);
        kategoriKutusu.setValue(null);
        adAlani.clear();
        fiyatAlani.clear();
        stokAlani.clear();
        ozelAlan.clear();
        ozelAlanEtiketi.setText("Özel bilgi:");
    }

    // ---------------- Ekle / Güncelle / Sil ----------------

    @FXML
    private void urunEkle() {
        try {
            Urun yeni = formdanUrunOlustur();
            urunYonetimi.urunEkle(yeni);
            Main.sistem.verileriKaydet();
            urunTablosunuYenile();
            formuTemizle();
            EkranYonetici.bilgiGoster("Ürün eklendi:\n" + yeni);
        } catch (IllegalArgumentException e) {
            EkranYonetici.hataGoster(e.getMessage());
        }
    }

    // Seçilen kategoriye göre doğru alt sınıftan nesne oluşturur.
    // KAVRAM: Upcasting – ElektronikUrun/GiyimUrunu/KitapUrunu nesnesi Urun tipinde döndürülür.
    private Urun formdanUrunOlustur() {
        String kategori = kategoriKutusu.getValue();
        if (kategori == null) {
            throw new IllegalArgumentException("Lütfen bir kategori seçin!");
        }
        String ad = GirdiKontrol.metinAl(adAlani, "Ürün adı");
        double fiyat = GirdiKontrol.ondalikSayiAl(fiyatAlani, "Fiyat");
        int stok = GirdiKontrol.tamSayiAl(stokAlani, "Stok");

        switch (kategori) {
            case "Elektronik":
                int garanti = GirdiKontrol.tamSayiAl(ozelAlan, "Garanti süresi");
                return new ElektronikUrun(ad, fiyat, stok, satici, garanti);
            case "Giyim":
                return new GiyimUrunu(ad, fiyat, stok, satici, GirdiKontrol.metinAl(ozelAlan, "Beden"));
            default:
                return new KitapUrunu(ad, fiyat, stok, satici, GirdiKontrol.metinAl(ozelAlan, "Yazar"));
        }
    }

    @FXML
    private void urunGuncelle() {
        Urun secili = seciliUrun();
        if (secili == null) {
            return;
        }
        try {
            String ad = GirdiKontrol.metinAl(adAlani, "Ürün adı");
            double fiyat = GirdiKontrol.ondalikSayiAl(fiyatAlani, "Fiyat");
            int stok = GirdiKontrol.tamSayiAl(stokAlani, "Stok");
            urunYonetimi.urunGuncelle(secili, ad, fiyat, stok);
            ozelBilgiyiGuncelle(secili);
            Main.sistem.verileriKaydet();
            urunTablosunuYenile();
            EkranYonetici.bilgiGoster("Ürün güncellendi.");
        } catch (IllegalArgumentException e) {
            EkranYonetici.hataGoster(e.getMessage());
        }
    }

    // KAVRAM: instanceof + downcasting – özel alanın setter'ı sadece alt sınıfta var.
    private void ozelBilgiyiGuncelle(Urun urun) {
        if (urun instanceof ElektronikUrun) {
            ((ElektronikUrun) urun).setGarantiSuresiAy(GirdiKontrol.tamSayiAl(ozelAlan, "Garanti süresi"));
        } else if (urun instanceof GiyimUrunu) {
            ((GiyimUrunu) urun).setBeden(GirdiKontrol.metinAl(ozelAlan, "Beden"));
        } else if (urun instanceof KitapUrunu) {
            ((KitapUrunu) urun).setYazar(GirdiKontrol.metinAl(ozelAlan, "Yazar"));
        }
    }

    @FXML
    private void urunSil() {
        Urun secili = seciliUrun();
        if (secili == null) {
            return;
        }
        if (EkranYonetici.onayIste("'" + secili.getAd() + "' silinsin mi?")) {
            urunYonetimi.urunSil(secili);
            Main.sistem.verileriKaydet();
            formuTemizle();
            urunTablosunuYenile();
        }
    }

    // ---------------- Stok ve indirim ----------------

    @FXML
    private void stokGuncelle() {
        Urun secili = seciliUrun();
        if (secili == null) {
            return;
        }
        try {
            urunYonetimi.stokGuncelle(secili, GirdiKontrol.tamSayiAl(yeniStokAlani, "Yeni stok"));
            Main.sistem.verileriKaydet();
            yeniStokAlani.clear();
            urunTablosunuYenile();
            formuDoldur(secili);
        } catch (IllegalArgumentException e) {
            EkranYonetici.hataGoster(e.getMessage());
        }
    }

    // KAVRAM: instanceof ile ARAYÜZ kontrolü + arayüze casting.
    // Sadece Indirimli arayüzünü uygulayan ürünlere (Elektronik, Giyim) indirim yapılabilir; kitaplara yapılamaz.
    @FXML
    private void indirimUygula() {
        Urun secili = seciliUrun();
        if (secili == null) {
            return;
        }
        if (!(secili instanceof Indirimli)) {
            EkranYonetici.hataGoster("'" + secili.getKategori() + "' kategorisindeki ürünlere indirim uygulanamaz.");
            return;
        }
        try {
            double yuzde = GirdiKontrol.ondalikSayiAl(indirimAlani, "İndirim %");
            Indirimli indirimli = (Indirimli) secili;
            indirimli.indirimUygula(yuzde / 100);   // her sınıf kendi kuralını uygular (polymorphism)
            Main.sistem.verileriKaydet();
            indirimAlani.clear();
            urunTablosunuYenile();
            formuDoldur(secili);
            EkranYonetici.bilgiGoster(String.format("İndirim uygulandı. Yeni fiyat: %.2f TL", secili.getFiyat()));
        } catch (IllegalArgumentException e) {
            EkranYonetici.hataGoster(e.getMessage());
        }
    }

    // Tabloda seçili ürünü döndürür; seçim yoksa uyarı gösterip null döner.
    private Urun seciliUrun() {
        Urun secili = urunTablosu.getSelectionModel().getSelectedItem();
        if (secili == null) {
            EkranYonetici.hataGoster("Lütfen önce tablodan bir ürün seçin.");
        }
        return secili;
    }

    @FXML
    private void cikisYap() {
        Oturum.cikisYap();
        EkranYonetici.ekranAc("giris.fxml", "Giriş");
    }
}
