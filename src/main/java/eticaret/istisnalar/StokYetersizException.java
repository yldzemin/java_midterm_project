package eticaret.istisnalar;

// KAVRAM: Özel istisna – "extends Exception" ile kendi istisna sınıfımızı yazdık.
// Exception'dan türediği için CHECKED istisnadır: fırlatan metot "throws" yazmak,
// çağıran yer de try-catch kullanmak (veya throws ile devretmek) zorundadır.
public class StokYetersizException extends Exception {

    public StokYetersizException(String mesaj) {
        // KAVRAM: super(...) – mesajı üst sınıfa (Exception) veriyoruz, getMessage() bunu döndürür.
        super(mesaj);
    }
}
