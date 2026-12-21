package eticaret.model;

import eticaret.arayuzler.Kaydedilebilir;
import eticaret.istisnalar.GecersizGirisException;

// KAVRAM: abstract sınıf – "new Kullanici(...)" YAZILAMAZ. Sadece alt sınıflarından
// (Musteri, Satici, Admin) nesne üretilir. Ortak alanları ve metotları burada topluyoruz.
// KAVRAM: Interface – Kullanici, Kaydedilebilir arayüzünü uygular; alt sınıflar bunu miras alır.
public abstract class Kullanici implements Kaydedilebilir {

    // KAVRAM: static – bu değişken nesneye değil SINIFA aittir; tüm kullanıcılar aynı sayacı paylaşır.
    // Her yeni kullanıcıda 1 artar, böylece her kullanıcıya otomatik benzersiz ID verilir.
    private static int sonId = 0;

    // KAVRAM: Kapsülleme – alanlar private, dışarıdan sadece getter/setter ile erişilir.
    // KAVRAM: final alan – id bir kere verilir, sonra değiştirilemez (setter'ı yok).
    private final int id;
    private String ad;
    private String email;
    private String sifre;

    // KAVRAM: Constructor – yeni kullanıcı oluşturulurken ID'yi static sayaçtan alır.
    // protected: sadece alt sınıflar (ve aynı paket) bu constructor'ı super(...) ile çağırabilir.
    protected Kullanici(String ad, String email, String sifre) {
        sonId++;
        this.id = sonId;
        // KAVRAM: this – "bu nesnenin" setter'ını çağırıyoruz; setter içindeki kontroller çalışsın diye.
        this.setAd(ad);
        this.setEmail(email);
        this.setSifre(sifre);
    }

    // KAVRAM: Constructor overloading – aynı isimde, farklı parametreli ikinci constructor.
    // Dosyadan okurken kullanıcının eski ID'si korunsun diye ID'yi dışarıdan alır.
    protected Kullanici(int id, String ad, String email, String sifre) {
        this.id = id;
        // Sayaç, dosyadan okunan en büyük ID'nin gerisinde kalmasın (yeni kullanıcılar çakışmasın).
        if (id > sonId) {
            sonId = id;
        }
        this.setAd(ad);
        this.setEmail(email);
        this.setSifre(sifre);
    }

    // KAVRAM: abstract metot – gövdesi yok; her alt sınıf kendi rolünü döndürmek ZORUNDA.
    public abstract String rolGetir();

    // Girilen şifre doğru mu? Yanlışsa kendi istisnamızı fırlatırız.
    // KAVRAM: throw / throws – "throws" bu metodun istisna fırlatabileceğini bildirir,
    // "throw" ise istisnayı gerçekten fırlatır.
    public void girisKontrol(String girilenSifre) throws GecersizGirisException {
        if (!this.sifre.equals(girilenSifre)) {
            throw new GecersizGirisException("Şifre hatalı!");
        }
    }

    // ---------------- Getter / Setter ----------------

    // KAVRAM: final metot – alt sınıflar bu metodu override EDEMEZ (ID mantığı değişmesin).
    public final int getId() {
        return id;
    }

    public String getAd() {
        return ad;
    }

    // KAVRAM: Kapsülleme – setter içinde kontrol yaparak hatalı veri girilmesini engelliyoruz.
    public void setAd(String ad) {
        if (ad == null || ad.trim().isEmpty()) {
            // IllegalArgumentException Java'nın hazır UNCHECKED istisnasıdır (RuntimeException'dan türer):
            // "throws" yazmak ve yakalamak zorunlu değildir.
            throw new IllegalArgumentException("Ad boş olamaz!");
        }
        this.ad = ad.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Geçersiz email: " + email);
        }
        // Email küçük harfle saklanır. toLowerCase(), I ve İ harflerini bilgisayarın diline göre farklı çevirir
        // (dili Türkçe olan bilgisayarda "ALI" → "alı"); bu yüzden önce İ, I ve ı harflerinin hepsini i yapıyoruz.
        // Aramadaki UrunYonetimi.kucukHarfYap() ile aynı yöntem.
        this.email = email.trim().replace('İ', 'i').replace('I', 'i').replace('ı', 'i').toLowerCase();
    }

    public String getSifre() {
        return sifre;
    }

    public void setSifre(String sifre) {
        if (sifre == null || sifre.length() < 4) {
            throw new IllegalArgumentException("Şifre en az 4 karakter olmalı!");
        }
        this.sifre = sifre;
    }

    // TableView için: PropertyValueFactory("rol") yazınca JavaFX getRol() metodunu arar.
    public String getRol() {
        return rolGetir();
    }

    // ---------------- Object metotlarını override etme ----------------

    // KAVRAM: Method overriding – Object sınıfından gelen toString()'i kendimize göre yazıyoruz.
    @Override
    public String toString() {
        return "#" + id + " " + ad + " (" + email + ") - " + rolGetir();
    }

    // KAVRAM: equals() override – iki kullanıcının email'i aynıysa "aynı kullanıcı" sayılır.
    // Bunu yazmasaydık equals() sadece "aynı nesne mi (aynı adres mi)" diye bakardı.
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        // KAVRAM: instanceof – obj gerçekten bir Kullanici mı?
        if (!(obj instanceof Kullanici)) {
            return false;
        }
        // KAVRAM: Downcasting – Object tipindeki obj'yi Kullanici tipine çeviriyoruz.
        Kullanici diger = (Kullanici) obj;
        return this.email.equals(diger.email);
    }

    // Java kuralı: equals() override edilince hashCode() da override edilmelidir
    // (eşit nesnelerin hashCode'u aynı olmalı). Biz HashMap kullanmadığımız için
    // projede etkisi yok, sadece kurala uymak için yazdık.
    @Override
    public int hashCode() {
        return email.hashCode();
    }

    // KAVRAM: Interface metodunu uygulama – Kaydedilebilir'deki dosyaSatiriOlustur().
    // Alt sınıflar bunu override edip sonuna kendi alanlarını ekler (super.dosyaSatiriOlustur() ile).
    @Override
    public String dosyaSatiriOlustur() {
        return rolGetir() + AYIRAC + id + AYIRAC + ad + AYIRAC + email + AYIRAC + sifre;
    }
}
