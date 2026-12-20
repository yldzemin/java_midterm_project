# Sınıf Diyagramları

Diyagramlar Mermaid ile yazıldı, GitHub'da kendiliğinden çizilir. Sade kalsın diye her sınıfın yalnızca önemli alan ve metotları gösterildi.

**İşaretler:** `-` private, `+` public, `#` protected, *italik* abstract, altı çizili static. Üçgen uçlu düz çizgi kalıtım (`extends`), üçgen uçlu kesikli çizgi arayüz uygulama (`implements`), dolu baklava "parçasıdır" anlamına gelir.

## 1. Kullanıcılar

```mermaid
classDiagram
    class Kaydedilebilir {
        <<interface>>
        +String AYIRAC$
        +dosyaSatiriOlustur()* String
        +konsolaYazdir() void
    }
    class Raporlanabilir {
        <<interface>>
        +double KOMISYON_ORANI$
        +raporOlustur()* String
    }
    class Kullanici {
        <<abstract>>
        -int sonId$
        -int id
        -String ad
        -String email
        -String sifre
        +rolGetir()* String
        +girisKontrol(String sifre) void
    }
    class Musteri {
        -double bakiye
        -Sepet sepet
        -ArrayList~Siparis~ siparisler
        +bakiyeYukle(double miktar) void
        +bakiyedenDus(double tutar) void
    }
    class Satici {
        -String magazaAdi
        -String onayDurumu
        -ArrayList~Urun~ urunler
        -ArrayList~AltSiparis~ gelenSiparisler
        +onayKontrol() void
        +netKazanc() double
        +raporOlustur() String
    }
    class Admin {
        <<final>>
        +rolGetir() String
    }
    Kaydedilebilir <|.. Kullanici
    Kullanici <|-- Musteri
    Kullanici <|-- Satici
    Kullanici <|-- Admin
    Raporlanabilir <|.. Satici
```

## 2. Ürünler

```mermaid
classDiagram
    class Comparable~Urun~ {
        <<interface>>
        +compareTo(Urun diger)* int
    }
    class Cloneable {
        <<interface>>
    }
    class Kaydedilebilir {
        <<interface>>
        +dosyaSatiriOlustur()* String
    }
    class Indirimli {
        <<interface>>
        +indirimUygula(double oran)* void
    }
    class Urun {
        <<abstract>>
        -int sonId$
        -int id
        -String ad
        -double fiyat
        -int stok
        -Satici satici
        #String kategori
        +kargoUcretiHesapla()* double
        +stokKontrol(int adet) void
        +compareTo(Urun diger) int
        +clone() Urun
    }
    class ElektronikUrun {
        -int garantiSuresiAy
        +kargoUcretiHesapla() double
        +indirimUygula(double oran) void
    }
    class GiyimUrunu {
        -String beden
        +kargoUcretiHesapla() double
        +indirimUygula(double oran) void
    }
    class KitapUrunu {
        -String yazar
        +kargoUcretiHesapla() double
    }
    Comparable~Urun~ <|.. Urun
    Cloneable <|.. Urun
    Kaydedilebilir <|.. Urun
    Urun <|-- ElektronikUrun
    Urun <|-- GiyimUrunu
    Urun <|-- KitapUrunu
    Indirimli <|.. ElektronikUrun
    Indirimli <|.. GiyimUrunu
```

## 3. Sepet ve sipariş

```mermaid
classDiagram
    class Musteri
    class Satici
    class Urun {
        <<abstract>>
    }
    class Sepet {
        -ArrayList~SepetKalemi~ kalemler
        +sepeteEkle(Urun urun) void
        +sepeteEkle(Urun urun, int adet) void
        +genelToplam() double
    }
    class SepetKalemi {
        -Urun urun
        -int adet
        +toplamTutar() double
    }
    class Siparis {
        -int id
        -GregorianCalendar tarih
        -String kargoTakipNo
        -ArrayList~AltSiparis~ altSiparisler
        +toplamTutar() double
        +toplamKomisyon() double
    }
    class AltSiparis {
        -ArrayList~SepetKalemi~ kalemler
        +toplamTutar() double
        +komisyonTutari() double
        +saticiKazanci() double
    }
    Musteri "1" *-- "1" Sepet
    Musteri "1" --> "*" Siparis : verir
    Sepet "1" *-- "*" SepetKalemi
    SepetKalemi "*" --> "1" Urun
    Siparis "1" *-- "1..*" AltSiparis
    AltSiparis "1" *-- "1..*" SepetKalemi
    AltSiparis "*" --> "1" Satici : ait
```

Sepetteki kalem ürünün kendisini, siparişteki kalem ise `clone()` ile alınmış kopyasını gösterir.

## 4. Servisler ve dosya işlemleri

```mermaid
classDiagram
    class EticaretSistemi {
        +verileriKaydet() void
    }
    class KullaniciYonetimi {
        -ArrayList~Kullanici~ kullanicilar
        +girisYap(String email, String sifre) Kullanici
        +musteriKayitOl(String ad, String email, String sifre) Musteri
        +saticiOnayla(Satici satici) void
    }
    class UrunYonetimi {
        -ArrayList~Urun~ urunler
        +urunAra(String kelime) ArrayList~Urun~
        +urunAra(double min, double max) ArrayList~Urun~
        +urunAra(String kategori, double max) ArrayList~Urun~
        +fiyataGoreSirala(ArrayList~Urun~ liste, boolean artan) void
    }
    class SiparisYonetimi {
        -ArrayList~Siparis~ siparisler
        +siparisVer(Musteri musteri) Siparis
        +raporOlustur() String
    }
    class DosyaIslemleri {
        -String klasorYolu
        +kullanicilariOku() ArrayList~Kullanici~
        +kullanicilariKaydet(ArrayList~Kullanici~ liste) void
    }
    class Raporlanabilir {
        <<interface>>
    }
    EticaretSistemi *-- KullaniciYonetimi
    EticaretSistemi *-- UrunYonetimi
    EticaretSistemi *-- SiparisYonetimi
    EticaretSistemi *-- DosyaIslemleri
    Raporlanabilir <|.. SiparisYonetimi
```

## 5. İstisnalar

```mermaid
classDiagram
    class Exception
    class StokYetersizException
    class YetersizBakiyeException {
        -double eksikTutar
        +getEksikTutar() double
    }
    class GecersizGirisException
    class SaticiOnaylanmamisException
    Exception <|-- StokYetersizException
    Exception <|-- YetersizBakiyeException
    Exception <|-- GecersizGirisException
    Exception <|-- SaticiOnaylanmamisException
```

## 6. Sipariş verilince ne oluyor?

```mermaid
sequenceDiagram
    actor M as Müşteri
    participant C as SepetController
    participant S as SiparisYonetimi
    participant K as Musteri
    participant D as EticaretSistemi
    M->>C: "Siparişi Ver" butonuna tıklar
    C->>S: siparisVer(musteri)
    S->>K: bakiyedenDus(tutar)
    alt Bakiye yetersiz
        K-->>C: YetersizBakiyeException
        C-->>M: Hata mesajı
    else Stok yetersiz
        S->>K: bakiyeYukle(tutar) ile iade
        S-->>C: StokYetersizException
        C-->>M: Hata mesajı
    else Her şey uygun
        S->>S: Stokları düşür, siparişi alt siparişlere böl
        S-->>C: Siparis
        C->>D: verileriKaydet()
        C-->>M: "Siparişiniz alındı"
    end
```
