package eticaret.arayuzler;

// KAVRAM: Interface – dosyaya kaydedilebilen her sınıf bu arayüzü uygular.
// Kullanici, Urun ve Siparis bu arayüzü "implements" eder.
public interface Kaydedilebilir {

    // KAVRAM: Arayüzde sabit – arayüzdeki değişkenler otomatik olarak public static final'dır.
    // Dosyadaki bir satırda alanları birbirinden ayırmak için kullanılır. Ör: "MUSTERI;1;Ali;ali@mail.com;1234"
    String AYIRAC = ";";

    // Arayüzdeki metotlar otomatik olarak public abstract'tır: gövdesi yoktur,
    // uygulayan sınıf bu metodu yazmak ZORUNDADIR.
    String dosyaSatiriOlustur();

    // KAVRAM: default metot – arayüzde gövdesi olan metot. Uygulayan sınıfların
    // bunu yazması gerekmez, hazır gelir. (İsterlerse override edebilirler.)
    default void konsolaYazdir() {
        System.out.println("[Dosya satırı] " + dosyaSatiriOlustur());
    }
}
