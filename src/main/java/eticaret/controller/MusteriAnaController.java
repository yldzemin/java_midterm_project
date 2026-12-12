package eticaret.controller;

import java.util.ArrayList;

import eticaret.Main;
import eticaret.Oturum;
import eticaret.istisnalar.StokYetersizException;
import eticaret.model.Musteri;
import eticaret.model.Urun;
import eticaret.servis.UrunYonetimi;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class MusteriAnaController {

    @FXML
    private Label hosgeldinEtiketi;
    @FXML
    private Label bakiyeEtiketi;
    @FXML
    private Label durumEtiketi;
    @FXML
    private TextField bakiyeAlani;
    @FXML
    private TextField aramaAlani;
    @FXML
    private ComboBox<String> kategoriKutusu;
    @FXML
    private TextField kategoriMaxAlani;
    @FXML
    private TextField minFiyatAlani;
    @FXML
    private TextField maxFiyatAlani;
    @FXML
    private TextField adetAlani;
    @FXML
    private TableView<Urun> urunTablosu;

    private Musteri musteri;
    private UrunYonetimi urunYonetimi;
    // Tabloda şu an gösterilen ürünler (arama/sıralama bu liste üzerinde yapılır).
    private ArrayList<Urun> gosterilenUrunler;

    // initialize(): FXMLLoader, @FXML alanlarını doldurduktan HEMEN SONRA bu metodu kendisi çağırır.
    // Ekran ilk açıldığında yapılacak hazırlıklar buraya yazılır.
    @FXML
    private void initialize() {
        // KAVRAM: Downcasting – Oturum'daki Kullanici aslında bir Musteri (giriş ekranı öyle yönlendirdi).
        musteri = (Musteri) Oturum.getAktifKullanici();
        urunYonetimi = Main.sistem.getUrunYonetimi();

        hosgeldinEtiketi.setText("Hoş geldiniz, " + musteri.getAd());
        // Kategori kutusunu UrunYonetimi'ndeki diziden dolduruyoruz.
        for (String kategori : UrunYonetimi.KATEGORILER) {
            kategoriKutusu.getItems().add(kategori);
        }
        bakiyeyiGuncelle();
        tumunuGoster();
    }

    // ArrayList'i tabloya koyar. TableView doğrudan ArrayList alamaz, "ObservableList" ister;
    // FXCollections.observableArrayList(...) ArrayList'i bu türe çevirir.
    private void tabloyuDoldur(ArrayList<Urun> urunler) {
        gosterilenUrunler = urunler;
        urunTablosu.setItems(FXCollections.observableArrayList(urunler));
        durumEtiketi.setText(urunler.size() + " ürün listeleniyor");
    }

    private void bakiyeyiGuncelle() {
        bakiyeEtiketi.setText(String.format("Bakiye: %.2f TL", musteri.getBakiye()));
    }

    // ---------------- Arama / filtre (urunAra OVERLOADING) ----------------

    // Tüm filtre kutularını temizler ve satıştaki bütün ürünleri gösterir.
    @FXML
    private void tumunuGoster() {
        aramaAlani.clear();
        kategoriKutusu.setValue(null);
        kategoriMaxAlani.clear();
        minFiyatAlani.clear();
        maxFiyatAlani.clear();
        tabloyuDoldur(urunYonetimi.satistakiUrunler());
    }

    // KAVRAM: Method overloading – urunAra(String)
    @FXML
    private void kelimeIleAra() {
        // Arama kutusu boşken Ara'ya / Enter'a basılırsa hata vermek yerine tüm ürünleri göster.
        if (aramaAlani.getText().trim().isEmpty()) {
            tumunuGoster();
            return;
        }
        try {
            String kelime = GirdiKontrol.metinAl(aramaAlani, "Arama");
            tabloyuDoldur(urunYonetimi.urunAra(kelime));
        } catch (IllegalArgumentException e) {
            EkranYonetici.hataGoster(e.getMessage());
        }
    }

    // KAVRAM: Method overloading – urunAra(String kategori, double maxFiyat)
    @FXML
    private void kategoriIleAra() {
        try {
            String kategori = kategoriKutusu.getValue();
            if (kategori == null) {
                throw new IllegalArgumentException("Lütfen bir kategori seçin!");
            }
            // Kutu boşsa üst sınır yok: Double.MAX_VALUE en büyük double değeridir.
            double max = GirdiKontrol.ondalikSayiAl(kategoriMaxAlani, "En fazla", Double.MAX_VALUE);
            tabloyuDoldur(urunYonetimi.urunAra(kategori, max));
        } catch (IllegalArgumentException e) {
            EkranYonetici.hataGoster(e.getMessage());
        }
    }

    // KAVRAM: Method overloading – urunAra(double minFiyat, double maxFiyat)
    @FXML
    private void fiyatAraligiIleAra() {
        try {
            double min = GirdiKontrol.ondalikSayiAl(minFiyatAlani, "En az", 0);
            double max = GirdiKontrol.ondalikSayiAl(maxFiyatAlani, "En fazla", Double.MAX_VALUE);
            if (min > max) {
                throw new IllegalArgumentException("En az fiyat, en fazla fiyattan büyük olamaz!");
            }
            tabloyuDoldur(urunYonetimi.urunAra(min, max));
        } catch (IllegalArgumentException e) {
            EkranYonetici.hataGoster(e.getMessage());
        }
    }

    // ---------------- Sıralama (Comparable) ----------------

    // fiyataGoreSirala içinde Collections.sort, Urun.compareTo() ile fiyata göre sıralar.
    @FXML
    private void ucuzdanPahaliya() {
        urunYonetimi.fiyataGoreSirala(gosterilenUrunler, true);
        tabloyuDoldur(gosterilenUrunler);
    }

    @FXML
    private void pahalidanUcuza() {
        urunYonetimi.fiyataGoreSirala(gosterilenUrunler, false);
        tabloyuDoldur(gosterilenUrunler);
    }

    // ---------------- Sepet ve detay ----------------

    @FXML
    private void sepeteEkle() {
        Urun secili = urunTablosu.getSelectionModel().getSelectedItem();
        if (secili == null) {
            EkranYonetici.hataGoster("Lütfen tablodan bir ürün seçin.");
            return;
        }
        try {
            int adet = GirdiKontrol.tamSayiAl(adetAlani, "Adet");
            musteri.getSepet().sepeteEkle(secili, adet);
            durumEtiketi.setText(adet + " x " + secili.getAd() + " sepete eklendi.");
        } catch (StokYetersizException e) {
            EkranYonetici.hataGoster(e.getMessage());
        } catch (IllegalArgumentException e) {
            EkranYonetici.hataGoster(e.getMessage());
        }
    }

    // KAVRAM: Polymorphism – toString() ürünün gerçek türüne göre çalışır
    // (elektronikte garanti, giyimde beden, kitapta yazar gösterilir).
    @FXML
    private void detayGoster() {
        Urun secili = urunTablosu.getSelectionModel().getSelectedItem();
        if (secili == null) {
            EkranYonetici.hataGoster("Lütfen tablodan bir ürün seçin.");
            return;
        }
        EkranYonetici.bilgiGoster(secili.toString());
    }

    // ---------------- Bakiye ve menü ----------------

    @FXML
    private void bakiyeYukle() {
        try {
            double miktar = GirdiKontrol.ondalikSayiAl(bakiyeAlani, "Tutar");
            musteri.bakiyeYukle(miktar);
            Main.sistem.verileriKaydet();
            bakiyeyiGuncelle();
            bakiyeAlani.clear();
        } catch (IllegalArgumentException e) {
            EkranYonetici.hataGoster(e.getMessage());
        }
    }

    @FXML
    private void sepeteGit() {
        EkranYonetici.ekranAc("sepet.fxml", "Sepetim");
    }

    @FXML
    private void siparislereGit() {
        EkranYonetici.ekranAc("siparislerim.fxml", "Siparişlerim");
    }

    @FXML
    private void cikisYap() {
        // Sepet dosyaya kaydedilmez; çıkış yapınca boşaltılır (bir sonraki girişte güncel fiyatlarla başlansın).
        musteri.getSepet().bosalt();
        Oturum.cikisYap();
        EkranYonetici.ekranAc("giris.fxml", "Giriş");
    }
}
