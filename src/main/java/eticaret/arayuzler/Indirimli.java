package eticaret.arayuzler;

// KAVRAM: Interface – indirim uygulanabilen ürünler bu arayüzü uygular.
// ElektronikUrun ve GiyimUrunu uygular, KitapUrunu uygulamaz.
// Böylece "if (urun instanceof Indirimli)" ile hangi ürüne indirim yapılabileceğini anlarız.
public interface Indirimli {

    // oran: 0.20 = %20 indirim. Her sınıf kendi kuralına göre uygular
    // (ör. elektronikte en fazla %30, giyimde en fazla %70).
    void indirimUygula(double oran);
}
