package eticaret.istisnalar;

// KAVRAM: Özel istisna – yanlış email/şifre girildiğinde fırlatılır (checked).
public class GecersizGirisException extends Exception {

    public GecersizGirisException(String mesaj) {
        super(mesaj);
    }
}
