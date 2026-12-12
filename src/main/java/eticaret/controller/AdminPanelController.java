package eticaret.controller;

import eticaret.Main;
import eticaret.Oturum;
import eticaret.arayuzler.Raporlanabilir;
import eticaret.model.Kullanici;
import eticaret.model.Musteri;
import eticaret.model.Satici;
import eticaret.model.Siparis;
import eticaret.servis.KullaniciYonetimi;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;

public class AdminPanelController {

    @FXML
    private TableView<Satici> saticiTablosu;
    @FXML
    private Label bekleyenEtiketi;
    @FXML
    private TableView<Kullanici> kullaniciTablosu;
    @FXML
    private TableView<Siparis> siparisTablosu;
    @FXML
    private TextArea raporAlani;

    private KullaniciYonetimi kullaniciYonetimi;

    @FXML
    private void initialize() {
        kullaniciYonetimi = Main.sistem.getKullaniciYonetimi();
        saticiTablosunuYenile();
        // KAVRAM: Polymorphism – tabloda Musteri, Satici ve Admin nesneleri birlikte (Kullanici tipinde).
        kullaniciTablosu.setItems(FXCollections.observableArrayList(kullaniciYonetimi.tumKullanicilar()));
        siparisTablosu.setItems(FXCollections.observableArrayList(Main.sistem.getSiparisYonetimi().tumSiparisler()));
        raporuOlustur();
    }

    private void saticiTablosunuYenile() {
        saticiTablosu.setItems(FXCollections.observableArrayList(kullaniciYonetimi.saticilar()));
        saticiTablosu.refresh();
        bekleyenEtiketi.setText("Onay bekleyen başvuru: " + kullaniciYonetimi.onayBekleyenSaticilar().size());
    }

    // ---------------- Satıcı onay / red ----------------

    @FXML
    private void saticiOnayla() {
        Satici secili = saticiTablosu.getSelectionModel().getSelectedItem();
        if (secili == null) {
            EkranYonetici.hataGoster("Lütfen bir satıcı seçin.");
            return;
        }
        kullaniciYonetimi.saticiOnayla(secili);
        Main.sistem.verileriKaydet();
        saticiTablosunuYenile();
        raporuOlustur();
    }

    @FXML
    private void saticiReddet() {
        Satici secili = saticiTablosu.getSelectionModel().getSelectedItem();
        if (secili == null) {
            EkranYonetici.hataGoster("Lütfen bir satıcı seçin.");
            return;
        }
        kullaniciYonetimi.saticiReddet(secili);
        Main.sistem.verileriKaydet();
        saticiTablosunuYenile();
        raporuOlustur();
    }

    // ---------------- Kullanıcı detayı ----------------

    // KAVRAM: instanceof + downcasting – Kullanici listesindeki nesnenin gerçek türüne bakıp
    // o türe çeviriyoruz; böylece satıcıya/müşteriye özel bilgileri gösterebiliyoruz.
    @FXML
    private void kullaniciDetayi() {
        Kullanici secili = kullaniciTablosu.getSelectionModel().getSelectedItem();
        if (secili == null) {
            EkranYonetici.hataGoster("Lütfen bir kullanıcı seçin.");
            return;
        }
        String detay = secili.toString() + "\n\n";
        if (secili instanceof Satici) {
            Satici s = (Satici) secili;
            detay += "Mağaza: " + s.getMagazaAdi()
                    + "\nOnay durumu: " + s.getOnayDurumu()
                    + "\nÜrün sayısı: " + s.getUrunler().size()
                    + "\nGelen sipariş: " + s.getGelenSiparisler().size()
                    + String.format("%nNet kazanç: %.2f TL", s.netKazanc());
        } else if (secili instanceof Musteri) {
            Musteri m = (Musteri) secili;
            detay += String.format("Bakiye: %.2f TL", m.getBakiye())
                    + "\nSipariş sayısı: " + m.getSiparisler().size();
        } else {
            detay += "Platform yöneticisi.";
        }
        EkranYonetici.bilgiGoster(detay);
    }

    // ---------------- Rapor ----------------

    // KAVRAM: Interface ile polymorphism – SiparisYonetimi ve Satici farklı sınıflar ama ikisi de
    // Raporlanabilir. Hepsini Raporlanabilir tipinde aynı şekilde kullanıp raporOlustur() çağırıyoruz.
    private void raporuOlustur() {
        Raporlanabilir platform = Main.sistem.getSiparisYonetimi();   // upcasting (arayüz tipine)
        String metin = platform.raporOlustur() + "\n\n";
        for (Satici s : kullaniciYonetimi.saticilar()) {
            if (s.onayliMi()) {
                Raporlanabilir rapor = s;
                metin += rapor.raporOlustur() + "\n\n";
            }
        }
        raporAlani.setText(metin);
    }

    @FXML
    private void cikisYap() {
        Oturum.cikisYap();
        EkranYonetici.ekranAc("giris.fxml", "Giriş");
    }
}
