package eticaret.istisnalar;

// KAVRAM: Özel istisna – checked istisna (extends Exception).
// Bu istisna mesajın yanında ek bilgi de taşır: müşterinin ne kadar parası eksik.
public class YetersizBakiyeException extends Exception {

    private double eksikTutar;

    public YetersizBakiyeException(String mesaj, double eksikTutar) {
        super(mesaj);
        this.eksikTutar = eksikTutar;
    }

    public double getEksikTutar() {
        return eksikTutar;
    }
}
