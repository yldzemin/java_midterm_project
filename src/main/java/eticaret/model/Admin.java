package eticaret.model;

// KAVRAM: final sınıf – Admin'den başka bir sınıf türetilemez ("class X extends Admin" hata verir).
// Yetkili kullanıcı sınıfının kalıtımla değiştirilmesini istemediğimiz için final yaptık.
public final class Admin extends Kullanici {

    public Admin(String ad, String email, String sifre) {
        super(ad, email, sifre);
    }

    // Dosyadan okurken kullanılır.
    public Admin(int id, String ad, String email, String sifre) {
        super(id, ad, email, sifre);
    }

    @Override
    public String rolGetir() {
        return "ADMIN";
    }
}
