package eticaret.istisnalar;

// KAVRAM: Özel istisna – admin onayı almamış satıcı giriş yapmaya çalışınca fırlatılır (checked).
public class SaticiOnaylanmamisException extends Exception {

    public SaticiOnaylanmamisException(String mesaj) {
        super(mesaj);
    }
}
