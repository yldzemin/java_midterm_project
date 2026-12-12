package eticaret;

import eticaret.controller.EkranYonetici;
import eticaret.servis.EticaretSistemi;
import javafx.application.Application;
import javafx.event.EventHandler;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

// Programın başladığı sınıf.
// KAVRAM: Kalıtım – JavaFX uygulaması olmak için Application sınıfından türer ve start() metodunu override eder.
public class Main extends Application {

    // Tüm ekranların kullandığı sistem nesnesi (servisler + dosya işlemleri).
    // KAVRAM: static – tek bir nesne, her controller'dan Main.sistem diye erişilir.
    public static EticaretSistemi sistem;

    // KAVRAM: Overriding – JavaFX pencereyi hazırlayınca start() metodunu kendisi çağırır.
    // stage: programın ana penceresi.
    @Override
    public void start(Stage stage) {
        sistem = new EticaretSistemi();   // veriler/ klasöründen okur (yoksa örnek veri oluşturur)

        // KAVRAM: Olay tabanlı programlama + ANONİM İÇ SINIF
        // Bu bir anonim iç sınıftır: EventHandler<WindowEvent> arayüzünü uygulayan, ADI OLMAYAN bir sınıfı
        // burada tanımlayıp hemen ondan bir nesne oluşturuyoruz. Sadece bu tek yerde kullanılacağı için
        // ayrı bir dosyada sınıf yazmaya gerek yok.
        // İşe yaradığı yer: kullanıcı pencerenin X (kapat) düğmesine bastığında (olay), pencere (olay kaynağı)
        // bu dinleyicinin handle() metodunu çağırır ve tüm veriler dosyaya kaydedilir.
        stage.setOnCloseRequest(new EventHandler<WindowEvent>() {
            @Override
            public void handle(WindowEvent olay) {
                sistem.verileriKaydet();
                System.out.println("Program kapanıyor, veriler kaydedildi.");
            }
        });

        EkranYonetici.setPencere(stage);
        EkranYonetici.ekranAc("giris.fxml", "Giriş");
        stage.show();
    }

    public static void main(String[] args) {
        // launch(): JavaFX'i başlatır; JavaFX de start() metodunu çağırır.
        launch(args);
    }
}
