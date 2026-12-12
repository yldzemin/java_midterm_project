package eticaret.controller;

import eticaret.Main;
import eticaret.istisnalar.GecersizGirisException;
import eticaret.servis.KullaniciYonetimi;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;

public class KayitController {

    @FXML
    private RadioButton saticiSecenegi;
    @FXML
    private TextField adAlani;
    @FXML
    private TextField emailAlani;
    @FXML
    private PasswordField sifreAlani;
    @FXML
    private TextField magazaAlani;

    // Müşteri/Satıcı seçimi değişince çalışır: mağaza adı kutusu sadece satıcıda açık olur.
    @FXML
    private void rolDegisti() {
        magazaAlani.setDisable(!saticiSecenegi.isSelected());
    }

    @FXML
    private void kayitOl() {
        try {
            String ad = GirdiKontrol.metinAl(adAlani, "Ad Soyad");
            String email = GirdiKontrol.metinAl(emailAlani, "Email");
            String sifre = GirdiKontrol.metinAl(sifreAlani, "Şifre");
            KullaniciYonetimi ky = Main.sistem.getKullaniciYonetimi();

            if (saticiSecenegi.isSelected()) {
                String magaza = GirdiKontrol.metinAl(magazaAlani, "Mağaza adı");
                ky.saticiKayitOl(ad, email, sifre, magaza);
                Main.sistem.verileriKaydet();
                EkranYonetici.bilgiGoster("Başvurunuz alındı. Admin onayladıktan sonra giriş yapabilirsiniz.");
            } else {
                ky.musteriKayitOl(ad, email, sifre);
                Main.sistem.verileriKaydet();
                EkranYonetici.bilgiGoster("Kayıt başarılı! Şimdi giriş yapabilirsiniz.");
            }
            geriDon();
        } catch (GecersizGirisException e) {
            EkranYonetici.hataGoster(e.getMessage());
        } catch (IllegalArgumentException e) {
            // Boş alan, geçersiz email, kısa şifre gibi hatalar (setter'lardan veya GirdiKontrol'den gelir).
            EkranYonetici.hataGoster(e.getMessage());
        }
    }

    @FXML
    private void geriDon() {
        EkranYonetici.ekranAc("giris.fxml", "Giriş");
    }
}
