package eticaret.controller;

import eticaret.Main;
import eticaret.Oturum;
import eticaret.istisnalar.StokYetersizException;
import eticaret.istisnalar.YetersizBakiyeException;
import eticaret.model.Musteri;
import eticaret.model.Sepet;
import eticaret.model.SepetKalemi;
import eticaret.model.Siparis;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;

public class SepetController {

    @FXML
    private Label bakiyeEtiketi;
    @FXML
    private Label urunToplamEtiketi;
    @FXML
    private Label kargoToplamEtiketi;
    @FXML
    private Label genelToplamEtiketi;
    @FXML
    private TableView<SepetKalemi> sepetTablosu;

    private Musteri musteri;

    @FXML
    private void initialize() {
        musteri = (Musteri) Oturum.getAktifKullanici();   // KAVRAM: Downcasting
        ekraniGuncelle();
    }

    private void ekraniGuncelle() {
        Sepet sepet = musteri.getSepet();
        sepetTablosu.setItems(FXCollections.observableArrayList(sepet.getKalemler()));
        urunToplamEtiketi.setText(String.format("Ürünler: %.2f TL", sepet.urunToplami()));
        kargoToplamEtiketi.setText(String.format("Kargo: %.2f TL", sepet.kargoToplami()));
        genelToplamEtiketi.setText(String.format("Toplam: %.2f TL", sepet.genelToplam()));
        bakiyeEtiketi.setText(String.format("Bakiye: %.2f TL", musteri.getBakiye()));
    }

    @FXML
    private void seciliyiCikar() {
        SepetKalemi secili = sepetTablosu.getSelectionModel().getSelectedItem();
        if (secili == null) {
            EkranYonetici.hataGoster("Lütfen sepetten bir ürün seçin.");
            return;
        }
        musteri.getSepet().sepettenCikar(secili.getUrun());
        ekraniGuncelle();
    }

    // Tek ödeme yapılır; SiparisYonetimi siparişi satıcılara göre alt siparişlere böler.
    @FXML
    private void siparisVer() {
        try {
            Siparis siparis = Main.sistem.getSiparisYonetimi().siparisVer(musteri);
            Main.sistem.verileriKaydet();
            EkranYonetici.bilgiGoster("Siparişiniz alındı!\n\n" + siparisOzeti(siparis));
            ekraniGuncelle();
        } catch (StokYetersizException e) {
            // KAVRAM: Özel istisna yakalama – servis stok yetmezse parayı iade edip bu istisnayı tekrar fırlatır.
            EkranYonetici.hataGoster(e.getMessage() + "\nÖdemeniz alınmadı.");
            ekraniGuncelle();
        } catch (YetersizBakiyeException e) {
            // İstisnanın kendi alanı (eksik tutar) da kullanılıyor.
            EkranYonetici.hataGoster(e.getMessage()
                    + String.format("%nEksik tutar: %.2f TL. Ana ekrandan bakiye yükleyebilirsiniz.", e.getEksikTutar()));
        } catch (IllegalArgumentException e) {
            EkranYonetici.hataGoster(e.getMessage());   // ör. "Sepetiniz boş!"
        }
    }

    private String siparisOzeti(Siparis siparis) {
        return "Sipariş No: " + siparis.getId()
                + "\nKargo takip no: " + siparis.getKargoTakipNo()
                + "\nMağazalar: " + siparis.getMagazalarMetni()
                + "\nÖdenen: " + siparis.getToplamMetni();
    }

    @FXML
    private void geriDon() {
        EkranYonetici.ekranAc("musteri_ana.fxml", "Ürünler");
    }
}
