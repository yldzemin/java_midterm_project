package eticaret.controller;

import java.io.IOException;

import eticaret.Main;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

// Ekranlar arası geçişi ve kullanıcıya mesaj göstermeyi (Alert) tek yerde toplar.
// Tüm metotlar static: her controller EkranYonetici.ekranAc(...) diye doğrudan çağırabilir.
public class EkranYonetici {

    private static Stage pencere;   // programın tek ana penceresi

    public static void setPencere(Stage stage) {
        pencere = stage;
    }

    // Verilen .fxml dosyasını yükleyip pencerede gösterir.
    // .fxml dosyaları src/main/resources/eticaret/view/ klasöründedir.
    public static void ekranAc(String fxmlDosyasi, String baslik) {
        try {
            // FXMLLoader: .fxml dosyasını okur, içindeki bileşenleri oluşturur ve
            // fx:controller'da yazan Controller sınıfından bir nesne üretip @FXML alanlarını doldurur.
            Parent kok = FXMLLoader.load(Main.class.getResource("/eticaret/view/" + fxmlDosyasi));
            pencere.setScene(new Scene(kok));
            pencere.setTitle("E-Ticaret Platformu – " + baslik);
            pencere.sizeToScene();      // pencere boyutunu yeni ekrana göre ayarla
            pencere.centerOnScreen();
        } catch (IOException e) {
            // KAVRAM: Checked istisna – FXMLLoader.load() dosya okunamazsa IOException fırlatır.
            hataGoster("Ekran açılamadı: " + fxmlDosyasi + "\n" + e.getMessage());
        }
    }

    // ---------------- Mesaj kutuları (Alert) ----------------

    public static void hataGoster(String mesaj) {
        mesajGoster(AlertType.ERROR, "Hata", mesaj);
    }

    public static void bilgiGoster(String mesaj) {
        mesajGoster(AlertType.INFORMATION, "Bilgi", mesaj);
    }

    // "Tamam / İptal" soran onay kutusu. Kullanıcı Tamam'a basarsa true döner.
    public static boolean onayIste(String soru) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle("Onay");
        alert.setHeaderText(null);
        alert.setContentText(soru);
        alert.showAndWait();
        return alert.getResult() == ButtonType.OK;   // hangi butona basıldı?
    }

    private static void mesajGoster(AlertType tur, String baslik, String mesaj) {
        Alert alert = new Alert(tur);
        alert.setTitle(baslik);
        alert.setHeaderText(null);
        alert.setContentText(mesaj);
        alert.showAndWait();   // kullanıcı "Tamam"a basana kadar bekler
    }
}
