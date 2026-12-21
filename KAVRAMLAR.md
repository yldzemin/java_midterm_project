# NYP Kavramları ve Kodda Yerleri

Kodda her kavramın yanında `// KAVRAM: ...` etiketi var. IntelliJ'de **Ctrl+Shift+F** ile `KAVRAM` aratınca hepsi listelenir.

## Sınıf ve nesne

| Kavram | Dosya / metot | Açıklama |
|---|---|---|
| **Kapsülleme** | `Urun`: `setFiyat()`, `setStok()`; `Kullanici`: `setEmail()`, `setSifre()` | Alanlar `private`. Setter'lar hatalı değeri (negatif fiyat, kısa şifre) kabul etmez. |
| **Constructor** | `Kullanici(ad, email, sifre)` | Nesne oluşurken ID verir ve alanları setter'lar üzerinden doldurur. |
| **Constructor overloading** | `Musteri`, `ElektronikUrun`, `Siparis` | Aynı sınıfın farklı parametreli constructor'ları var: biri yeni kayıt, biri dosyadan okuma için. |
| **this** | `Kullanici` constructor'ı; `Musteri`: `this(ad, email, sifre, 0)` | `this.alan` bu nesneyi gösterir, `this(...)` aynı sınıfın diğer constructor'ını çağırır. |
| **static** | `Kullanici.sonId`, `Urun.sonId`, `Main.sistem`, `OrnekVeri.olustur()` | Nesneye değil sınıfa aittir. `sonId` tüm nesnelerce paylaşıldığı için otomatik artan ID üretir. |
| **final** | Sabit: `KOMISYON_ORANI`; alan: `id`; metot: `getId()`; sınıf: `Admin` | Sabit ve alan değişmez, metot override edilemez, sınıftan türetilemez. |
| **ArrayList** | `KullaniciYonetimi.kullanicilar`, `Sepet.kalemler` | Boyutu değişebilen liste. Ekleme, silme ve dolaşma için kullanılır. |
| **Dizi** | `UrunYonetimi.KATEGORILER`, `DosyaIslemleri.parcala()` | Sabit kategori listesi ve `split()` ile bölünen dosya satırları. |
| **Hazır sınıflar** | `Siparis`: `Random`, `GregorianCalendar` | Kargo takip numarası ve sipariş tarihi. |
| **switch-case** | `DosyaIslemleri.kullaniciOlustur()`, `SaticiPanelController.kategoriDegisti()` | Metne göre hangi nesnenin oluşturulacağını veya hangi etiketin yazılacağını seçer. |

## Kalıtım ve çok biçimlilik

| Kavram | Dosya / metot | Açıklama |
|---|---|---|
| **Kalıtım (extends)** | `Musteri`, `Satici`, `Admin` → `Kullanici`; `ElektronikUrun`, `GiyimUrunu`, `KitapUrunu` → `Urun` | Ortak alan ve metotlar üst sınıfta bir kez yazılır. |
| **super** | `Musteri`: `super(ad, email, sifre)`, `super.toString()` | Üst sınıfın constructor'ını veya metodunu çağırır. |
| **protected** | `Urun.kategori` | Alt sınıflar bu alana doğrudan erişir. |
| **Method overloading** | `UrunYonetimi.urunAra(...)` (3 tane), `Sepet.sepeteEkle(...)` (2 tane) | Metot adı aynı, parametreler farklı. Hangisinin çalışacağı derleme sırasında belli olur. |
| **Method overriding** | `rolGetir()`, `toString()`, `dosyaSatiriOlustur()` | Üst sınıftaki metot alt sınıfta yeniden yazılır. Hangisinin çalışacağı nesnenin gerçek türüne bağlıdır. |
| **equals()** | `Kullanici.equals()` (email), `Urun.equals()` (ID) | Yazılmasaydı yalnızca aynı nesne mi diye bakılırdı. `contains()` ve `remove()` de bunu kullanır. |
| **Polymorphism** | `SepetKalemi.kargoTutari()` → `urun.kargoUcretiHesapla()` | Değişken `Urun` tipinde ama ürünün gerçek türünün metodu çalışır. Elektronik 50 TL (5000 TL ve üstü bedava), giyim 30 TL, kitap 15 TL. |
| **Upcasting** | `SaticiPanelController.formdanUrunOlustur()` | Alt sınıf nesnesi `Urun` tipinde döndürülür, dönüşüm otomatiktir. |
| **Downcasting** | `MusteriAnaController.initialize()`: `(Musteri) Oturum.getAktifKullanici()` | Üst tipten alt tipe elle çevrilir, yanlışsa `ClassCastException` oluşur. |
| **instanceof** | `AdminPanelController.kullaniciDetayi()`, `KullaniciYonetimi.girisYap()` | Çevirmeden önce nesnenin gerçek türü kontrol edilir. |

## Soyut sınıf ve arayüz

| Kavram | Dosya / metot | Açıklama |
|---|---|---|
| **abstract sınıf** | `Kullanici`, `Urun` | `new Urun()` yazılamaz, yalnızca alt sınıflarından nesne üretilir. |
| **abstract metot** | `Kullanici.rolGetir()`, `Urun.kargoUcretiHesapla()` | Gövdesi yoktur, alt sınıflar yazmak zorundadır. |
| **interface** | `Indirimli`, `Raporlanabilir`, `Kaydedilebilir` | Sınıfın ne yapabildiğini söyler. Elektronik ve giyim `Indirimli`'dir, kitap değildir. |
| **extends + implements** | `Satici extends Kullanici implements Raporlanabilir` | Tek sınıftan türeyebilir ama birden fazla arayüz uygulanabilir. `Urun` üç arayüz uygular. |
| **Arayüzde sabit** | `Raporlanabilir.KOMISYON_ORANI`, `Kaydedilebilir.AYIRAC` | Otomatik olarak `public static final` olur. |
| **default metot** | `Kaydedilebilir.konsolaYazdir()` | Arayüzde gövdesi olan metot. Uygulayan sınıfların yazması gerekmez. |
| **Arayüz ile polymorphism** | `AdminPanelController.raporuOlustur()` | `Satici` ve `SiparisYonetimi` farklı sınıflardır, ikisi de `Raporlanabilir` olarak kullanılır. |
| **Comparable** | `Urun.compareTo()`, `UrunYonetimi.fiyataGoreSirala()` | `Collections.sort()` fiyat karşılaştırmasını `compareTo()` ile yapar. |
| **Cloneable** | `Urun.clone()`, `Siparis.sepettenAltSiparisleriOlustur()` | Siparişe ürünün kopyası konur. Satıcı sonradan fiyatı değiştirse de siparişteki fiyat aynı kalır. |
| **Sığ / derin kopya** | `Urun.clone()` yorumu, `Test.listeKopyalamaOrnegi()` | Sığ kopyada `satici` nesnesinin kendisi değil referansı kopyalanır. Derin kopyada o da ayrıca kopyalanırdı. |

## İstisnalar ve dosya işlemleri

| Kavram | Dosya / metot | Açıklama |
|---|---|---|
| **Özel istisna** | `StokYetersizException`, `YetersizBakiyeException`, `GecersizGirisException`, `SaticiOnaylanmamisException` | `extends Exception` ile yazılan checked istisnalar. `YetersizBakiyeException` eksik tutarı da taşır. |
| **throw / throws** | `Urun.stokKontrol()`, `Kullanici.girisKontrol()` | `throw` istisnayı fırlatır, `throws` metodun fırlatabileceğini bildirir. |
| **Birden fazla catch** | `GirisController.girisYap()`, `SepetController.siparisVer()` | Her istisna türü için ayrı blok çalışır. |
| **try-catch-finally** | `DosyaIslemleri.satirlariYaz()`, `satirlariOku()` | `finally` hata olsa da olmasa da çalışır ve dosyayı kapatır. |
| **Yeniden fırlatma** | `SiparisYonetimi.siparisVer()` | Stok yetmezse önce ödeme iade edilir, sonra aynı istisna `throw e` ile tekrar fırlatılır. |
| **Checked / unchecked** | `FileNotFoundException` / `IllegalArgumentException` | Checked olanı yakalamak veya bildirmek zorunludur, unchecked için zorunlu değildir. |
| **Dosyaya yazma** | `DosyaIslemleri.satirlariYaz()` | `PrintWriter` ile her nesne bir satır olarak yazılır. |
| **Dosyadan okuma** | `DosyaIslemleri.satirlariOku()` | `Scanner` ile satır satır okunur. Bozuk satır atlanır, program çökmez. |
| **File** | `DosyaIslemleri` constructor'ı | Klasör yoksa `mkdirs()` ile oluşturur. |

## Olay tabanlı programlama ve MVC

| Kavram | Dosya / metot | Açıklama |
|---|---|---|
| **Olay tabanlı programlama** | `giris.fxml`: `onAction="#girisYap"` → `GirisController.girisYap()` | Butona tıklanınca (olay) JavaFX ilgili metodu çağırır. |
| **İç sınıf** | `SaticiPanelController.UrunSecimDinleyicisi` | Dış sınıfın `private` alanlarına erişir. Tabloda ürün seçilince formu doldurur. |
| **Anonim iç sınıf** | `Main.start()`, `SiparislerimController.initialize()` | Adı olmayan, tek yerde kullanılan dinleyici. Pencere kapanırken verileri kaydeder. |
| **MVC** | Model: `model/`; View: `.fxml`; Controller: `controller/` | Veri, görünüm ve olayları yöneten kod ayrıdır. İş kuralları `servis/` paketindedir. |

## Hocanın sorabileceği sorular

**Neden `Urun` arayüz değil de soyut sınıf?**
Ürünlerin ortak alanları (ad, fiyat, stok) ve ortak metotları var. Arayüzde nesneye ait alan tutulamaz.

**Overloading ile overriding farkı ne?**
Overloading'de ad aynı, parametreler farklıdır ve seçim derlemede yapılır. Overriding'de alt sınıf aynı metodu yeniden yazar ve seçim çalışma anında yapılır.

**Ödeme alındıktan sonra stok yetmezse ne oluyor?**
`siparisVer()` istisnayı yakalar, parayı iade eder ve istisnayı yeniden fırlatır. Stoklar düşülmeden önce tüm ürünler kontrol edildiği için sipariş yarım kalmaz.

**Satıcı fiyatı değiştirirse eski sipariş değişir mi?**
Hayır. Siparişte ürünün `clone()` ile alınmış kopyası durur.

**Şifreler neden düz metin?**
Ders kapsamında dosyaya yazmayı göstermek için. Gerçek bir uygulamada şifreler özetlenerek (hash) saklanmalıdır.

**Aramada ve email'de neden `I` ve `İ` harfleri değiştiriliyor?**
`toLowerCase()` bu harfleri bilgisayarın diline göre farklı çevirir; dili Türkçe olan bilgisayarda "ALI" → "alı" olur. `kucukHarfYap()` (aramada) ve `Kullanici.setEmail()` önce İ, I ve ı harflerinin hepsini `i` yapar, böylece her bilgisayarda aynı sonuç çıkar.
