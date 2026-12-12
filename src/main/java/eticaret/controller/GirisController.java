package eticaret.controller;

import eticaret.Main;
import eticaret.Oturum;
import eticaret.istisnalar.GecersizGirisException;
import eticaret.istisnalar.SaticiOnaylanmamisException;
import eticaret.model.Kullanici;
import eticaret.model.Musteri;
import eticaret.model.Satici;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

// KAVRAM: MVC – Controller. giris.fxml (View) ile servis/model katmanı arasında köprü kurar.
public class GirisController {

    // @FXML: bu alanı FXMLLoader doldurur. Alan adı, .fxml'deki fx:id ile AYNI olmalı.
    @FXML
    private TextField emailAlani;
    @FXML
    private PasswordField sifreAlani;

    // KAVRAM: Olay tabanlı programlama – .fxml'de onAction="#girisYap" yazdığı için
    // "Giriş Yap" butonuna tıklanınca (olay) bu metot çağrılır.
    @FXML
    private void girisYap() {
        try {
            String email = GirdiKontrol.metinAl(emailAlani, "Email");
            String sifre = GirdiKontrol.metinAl(sifreAlani, "Şifre");
            Kullanici kullanici = Main.sistem.getKullaniciYonetimi().girisYap(email, sifre);
            Oturum.girisYap(kullanici);
            roleGoreEkranAc(kullanici);
        } catch (GecersizGirisException e) {
            // KAVRAM: Birden fazla catch – hangi istisna geldiyse onun mesajı gösterilir.
            EkranYonetici.hataGoster(e.getMessage());
        } catch (SaticiOnaylanmamisException e) {
            EkranYonetici.hataGoster(e.getMessage());
        } catch (IllegalArgumentException e) {
            EkranYonetici.hataGoster(e.getMessage());
        }
    }

    // KAVRAM: instanceof – giriş yapan kullanıcının gerçek türüne göre doğru ekran açılır.
    private void roleGoreEkranAc(Kullanici kullanici) {
        if (kullanici instanceof Musteri) {
            EkranYonetici.ekranAc("musteri_ana.fxml", "Ürünler");
        } else if (kullanici instanceof Satici) {
            EkranYonetici.ekranAc("satici_panel.fxml", "Satıcı Paneli");
        } else {
            EkranYonetici.ekranAc("admin_panel.fxml", "Admin Paneli");
        }
    }

    @FXML
    private void kayitEkraninaGit() {
        EkranYonetici.ekranAc("kayit.fxml", "Kayıt Ol");
    }
}
