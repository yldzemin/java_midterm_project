package eticaret.istisnalar;

// KAVRAM: Özel istisna – girişte veya kayıtta bilgi hatalıysa fırlatılır, ör. "Şifre hatalı!" (checked).
public class GecersizGirisException extends Exception {

    public GecersizGirisException(String mesaj) {
        super(mesaj);
    }
}
