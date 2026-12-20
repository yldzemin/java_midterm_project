# Çok Satıcılı E-Ticaret Platformu

Nesne Yönelimli Programlama dersi projesi. Birden fazla satıcının ürün sattığı, Java ve JavaFX ile yazılmış bir masaüstü uygulaması.

- **Web sürümü:** https://yldzemin.github.io/java_midterm_project_web/
- **Kavramlar ve kodda yerleri:** [KAVRAMLAR.md](KAVRAMLAR.md)
- **Sınıf diyagramları:** [UML.md](UML.md)
- **Kaynaklar:** [kaynakcalar.txt](kaynakcalar.txt)

## Neler yapılabiliyor?

| Rol | İşlemler |
|---|---|
| **Müşteri** | Kayıt ve giriş, ürün arama, filtreleme, fiyata göre sıralama, sepet, bakiye yükleme, sipariş verme, sipariş geçmişi |
| **Satıcı** | Kayıt (admin onayı bekler), ürün ekleme, güncelleme, silme, stok ve indirim, gelen siparişler, satış raporu |
| **Admin** | Satıcı onaylama ve reddetme, tüm kullanıcılar ve siparişler, platform komisyon raporu |

Müşteri tek ödeme yapar, sipariş satıcılara göre **alt siparişlere** bölünür. Her satıcı yalnızca kendi kısmını görür. Platform, ürün tutarından %10 komisyon alır (kargo ücretinden almaz).

## Çalıştırma

**Gereken:** JDK 17 veya üstü. Maven kurmaya gerek yok, `mvnw` kendisi indirir. İlk çalıştırmada internet gerekir.

```bash
./mvnw javafx:run        # Linux / Mac
mvnw.cmd javafx:run      # Windows
```

### IntelliJ IDEA ile

1. **File → Open** ile proje klasörünü (içinde `pom.xml` olan klasörü) açın.
2. Sorarsa **Load Maven Project** deyin ve JavaFX'in inmesini bekleyin.
3. **File → Project Structure → Project** bölümünde SDK olarak 17 veya üstünü seçin.
4. Sağdaki **Maven** panelinden **Plugins → javafx → javafx:run** satırına çift tıklayın.

### Hata alırsanız

| Hata | Çözüm |
|---|---|
| `package javafx... does not exist` | Maven panelinde **Reload All Maven Projects** düğmesine basın. |
| `JavaFX runtime components are missing` | `Main`'i doğrudan değil, `javafx:run` ile çalıştırın. |
| `release version 17 not supported` | Project Structure'da seçili JDK eskidir, 17 veya üstünü seçin. |
| `module not found` veya `module eticaret does not open ...` | `module-info.java` dosyasının `src/main/java` içinde olduğunu ve `requires` / `opens` satırlarının silinmediğini kontrol edin. |
| `mvnw: Permission denied` | `chmod +x mvnw` yazın. |

## Örnek hesaplar

| Rol | Email | Şifre |
|---|---|---|
| Admin | `admin@eticaret.com` | `admin123` |
| Satıcı (elektronik) | `tekno@eticaret.com` | `1234` |
| Satıcı (giyim) | `moda@eticaret.com` | `1234` |
| Satıcı (kitap) | `kitap@eticaret.com` | `1234` |
| Satıcı (onay bekliyor) | `yeni@eticaret.com` | `1234` |
| Müşteri | `ali@mail.com` | `1234` |
| Müşteri | `ayse@mail.com` | `1234` |

Veriler `veriler/` klasöründeki `.txt` dosyalarında saklanır. Örnek verilerle baştan başlamak için uygulama kapalıyken bu klasördeki üç dosyayı silin; program açılışta yeniden oluşturur.

## Sunum için kısa senaryo

1. **Müşteri** (`ali@mail.com`): Farklı mağazalardan iki ürünü sepete ekleyin ve sipariş verin.
2. **Satıcı** (`tekno@eticaret.com`): Siparişin yalnızca bu mağazaya ait kısmının göründüğünü gösterin.
3. **Satıcı**: Elektronik bir ürüne %50 indirim deneyin. Sınır %30 olduğu için hata mesajı çıkar.
4. **Admin** (`admin@eticaret.com`): Bekleyen satıcıyı onaylayın ve komisyon raporunu açın.

## Proje yapısı (MVC)

```
src/main/java/eticaret/
  Main.java        Programın başlangıcı (JavaFX Application)
  Oturum.java      Giriş yapmış kullanıcı
  model/           Model: Kullanici, Urun, Sepet, Siparis...
  arayuzler/       Indirimli, Raporlanabilir, Kaydedilebilir
  istisnalar/      Kendi istisna sınıflarımız
  servis/          İş kuralları: kullanıcı, ürün ve sipariş yönetimi
  dosya/           Dosyaya yazma ve dosyadan okuma
  controller/      Controller: her ekran için bir sınıf
  Test.java, ServisTest.java    Konsoldan çalışan testler
src/main/resources/eticaret/view/    View: .fxml ekranları (Scene Builder ile açılır)
web/             Web sürümünün ekranları (ek çalışma)
```

## Konsol testleri

```bash
./mvnw compile
java -cp target/classes eticaret.Test          # model sınıfları
java -cp target/classes eticaret.ServisTest    # servisler ve dosya işlemleri
```

## Web sürümü

JavaFX tarayıcıda çalışmadığı için web sürümünde ekranlar HTML ve JavaScript ile ayrıca yazıldı. Model, servis, dosya ve istisna sınıfları aynıdır; derlenmiş halleri tarayıcıda CheerpJ ile çalışır. Java kodu değişince `./web/hazirla.sh` komutu `web/eticaret.jar` dosyasını yeniden oluşturur.
