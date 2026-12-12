// Java modül tanımı. JavaFX 11'den beri ayrı modüller halinde geldiği için
// programımızın hangi JavaFX modüllerini kullandığını burada yazmak zorundayız.
module eticaret {
    requires javafx.controls;   // Button, TableView, Alert gibi bileşenler
    requires javafx.fxml;       // .fxml ekranlarını yüklemek için

    // "opens": JavaFX'in bu paketlerdeki sınıflara reflection (çalışırken içine bakma) ile erişmesine izin verir.
    // - controller: FXMLLoader, @FXML alanlarını doldurup onAction metotlarını çağırabilsin.
    // - model: TableView'daki PropertyValueFactory, getAd(), getFiyat() gibi getter'ları çağırabilsin.
    opens eticaret.controller to javafx.fxml;
    opens eticaret.model to javafx.base;

    // Main sınıfının bulunduğu paket dışarıya açılır (JavaFX, Main'i başlatabilsin).
    exports eticaret;
}
