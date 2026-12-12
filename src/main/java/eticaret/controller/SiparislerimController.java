package eticaret.controller;

import eticaret.Oturum;
import eticaret.model.Musteri;
import eticaret.model.Siparis;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;

public class SiparislerimController {

    @FXML
    private TableView<Siparis> siparisTablosu;
    @FXML
    private TextArea detayAlani;

    @FXML
    private void initialize() {
        Musteri musteri = (Musteri) Oturum.getAktifKullanici();
        siparisTablosu.setItems(FXCollections.observableArrayList(musteri.getSiparisler()));

        // KAVRAM: Olay dinleyici (listener) + ANONİM İÇ SINIF
        // Bu bir anonim iç sınıftır: ChangeListener<Siparis> arayüzünü uygulayan adsız bir sınıf.
        // Olay kaynağı: tablonun "seçili satır" bilgisi. Kullanıcı başka bir satıra tıklayınca (olay)
        // changed() metodu otomatik çağrılır ve seçilen siparişin detayı alttaki kutuya yazılır.
        // (Parametredeki "? extends Siparis" ifadesi JavaFX'in bu metot için istediği hazır imzadır.)
        siparisTablosu.getSelectionModel().selectedItemProperty().addListener(new ChangeListener<Siparis>() {
            @Override
            public void changed(ObservableValue<? extends Siparis> gozlenen, Siparis eskiSecim, Siparis yeniSecim) {
                if (yeniSecim != null) {
                    // KAVRAM: Polymorphism / toString() override – sipariş kendi alt siparişleriyle yazdırılır.
                    detayAlani.setText(yeniSecim.toString());
                }
            }
        });
    }

    @FXML
    private void geriDon() {
        EkranYonetici.ekranAc("musteri_ana.fxml", "Ürünler");
    }
}
