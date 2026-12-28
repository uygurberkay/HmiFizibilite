# HMI Fizibilite Asistanı

Endüstriyel kontrol paneli (HMI) kartının fizibilite aşamasında tasarımcıya yardım eden çok etmenli bir uygulama. Kullanıcı ne istediğini Türkçe yazar. Üç ajan bellek ve güç ihtiyacını hesaplar, bütçeye ve teslim süresine uyan parçaları bulur ve onaylanan tasarımın raporunu hazırlar.

JaCaMo (Jason, CArtAgO, Moise) ve Gemini ile yazıldı. Temel ilkesi: **Gemini anlar ve anlatır, ajanlar karar verir, sayılar koddan ve parça tablosundan gelir.**

![7 inç bütçeyi aşınca 5 inç öneriliyor](docs/ekranlar/senaryo3.jpg)

## Nasıl çalışır?

| Ajan | Görevi |
|---|---|
| Gereksinim | Kullanıcıyla konuşur, eksik bilgiyi sorar, onay alır, raporu verir |
| Tasarım | Ekrana göre en az RAM ve güç değerini belirler; çözüm çıkmazsa bir küçük ekranı dener |
| Tedarik | Koşullara uyan en ucuz parça setini seçer; bütçe ve süreyi gevşetmez |

- **Ortam (CArtAgO):** Ajanlar onaylanan gereksinimleri ortak panodan okur. Hesap, parça tablosu, dil modeli, terminal ve web arayüzü de birer artifact'tır.
- **Mesajlar (Jason):** Ajanlar istek ve sonuçları birbirine mesajla gönderir.
- **Organizasyon (Moise):** Üç rol vardır. İlk tasarımın adımlarını yükümlülükler sıraya koyar, sonraki değişiklikler mesajlarla yürür.

**Gemini'nin rolü:** Kullanıcının cümlesini alanlara ayırır, soruları doğal bir dille yazar ve raporun gerekçesini anlatır. Parça veya boyut seçmez. Verdiği değerler kodda kontrol edilir, verilerde olmayan bir sayı içeren gerekçe reddedilir. Anahtar yoksa veya Gemini hata verirse ajan kurallı çözümleyiciye geçer ve akış devam eder.

**Hesaplar:** RAM = genişlik × yükseklik × 2 bayt × 2 görüntü tamponu. Güç = kart yükü + %25 pay.

## Çalıştırma

Java 21 gerekir. Gradle'ı ayrıca kurmak gerekmez. İlk çalıştırma bağımlılıkları indirdiği için internet ister.

| Sistem | Çalıştır | Test et |
|---|---|---|
| macOS / Linux | `./gradlew run` | `./gradlew test` |
| Windows | `.\gradlew.bat run` | `.\gradlew.bat test` |

Üç ajan da terminalde `hazır` yazınca tarayıcıda <http://localhost:8080> adresini açın. Port doluysa `main.jcm` içindeki `UiArtifact(8080)` sayısını değiştirin.

### Gemini'yi açmak (isteğe bağlı)

Uygulama anahtarı `GEMINI_API_KEY` ortam değişkeninden okur. Uygulamayı aynı terminalde başlatın:

```bash
# macOS / Linux
export GEMINI_API_KEY="anahtarınız"
```

```powershell
# Windows PowerShell
$env:GEMINI_API_KEY="anahtarınız"
```

Anahtarı depoya koymayın. Kullanılan model: `gemini-3.5-flash-lite`.

## Demo

| Adım | Yapılan | Sonuç |
|---|---|---|
| 1 | "Fabrika için panel istiyorum" yazın | Ekran boyutu ve bütçe sorulur |
| 2 | "4,3 inç, bütçem 50 dolar" yazın, önerilen koşulları onaylayın | 38 USD, 14 gün |
| 3 | "Ekranı 7 inç yapalım" yazın, istenirse koşulları onaylayın | 57 USD bütçeyi aşar, 5 inç 49 USD önerilir |
| 4 | 5 inçi onaylayın | Rapor çıkar |
| 5 | Uygulama açıkken `data/parcalar.csv` içinde DSP02 fiyatını 20'den 23'e çıkarın | 5 inç 52 USD olur, 4,3 inç 38 USD önerilir |

Demodan sonra DSP02 fiyatını yeniden 20 yapın. Gerçek çalıştırmaların sonuçları ve ekran görüntüleri: [docs/test_senaryolari.md](docs/test_senaryolari.md)

## Klasörler

| Yol | İçerik |
|---|---|
| `main.jcm` | Ajanları, ortamı ve organizasyonu başlatan dosya |
| `src/agt/` | Üç ajanın planları (Jason) |
| `src/env/hmi/` | Artifact'lar, hesaplar ve Gemini bağlantısı (Java) |
| `src/org/fizibilite.xml` | Roller, hedefler ve yükümlülükler (Moise) |
| `src/resources/index.html` | Web arayüzü |
| `src/test/` | Otomatik testler |
| `data/parcalar.csv` | 12 parçalık örnek tablo |
| `docs/` | [Ajan ve artifact sözleşmesi](docs/SOZLESME.md), [arayüz tarifi](docs/ARAYUZ.md), [senaryo testleri](docs/test_senaryolari.md) |

## Sınırlar

- Parça tablosundaki fiyatlar, teslim süreleri ve donanım değerleri demo amaçlıdır.
- Katalogda yalnızca 4,3, 5 ve 7 inç ekran vardır.
- `AkisTest` gerçek tabloyu kullanır; fiyatlar değişirse testteki tutarlar da güncellenmelidir.
- Windows terminalinden yazılan "ı" harfi bozuk geçebilir, mesajları tarayıcıdan yazın.

## Ekip

- **Berkay Uygur** ([@uygurberkay](https://github.com/uygurberkay)): ajanlar, artifact'lar, Moise organizasyonu ve web arayüzü
- **Didem** ([@DidemMug](https://github.com/DidemMug)): Gemini bağlantısı ve senaryo testleri
