# Senaryo testleri

Tarih: 28 Aralık 2026. Sürüm: `main`, c8a327a. Uygulama Windows'ta `gradlew.bat` ile çalıştırıldı, mesajlar http://localhost:8080 adresindeki arayüzden gönderildi. Senaryo 1-6'da Gemini açıktı.

| No | Yapılan | Beklenen | Gerçek sonuç | Geçti mi? |
|---|---|---|---|---|
| 1 | "Fabrika için panel istiyorum" yazıldı | Ekran boyutu ve bütçe sorulur, hesap başlamaz | "Ekran kaç inç olsun ve parçalar için en fazla kaç dolar harcayabilirsiniz?" soruldu, tasarım başlamadı | Evet |
| 2 | "4,3 inç, bütçem 50 dolar" yazıldı; önerilen 24 V, RS-485, 30 gün koşulları onaylandı | 38 USD, 14 gün | 4,3 inç ekran, 38 USD, 14 gün önerildi (MCU01, PSU01, en az 510 KiB RAM) | Evet |
| 3 | "Ekranı 7 inç yapalım" yazıldı | 57 USD ile bütçe aşılır, 5 inç 49 USD önerilir | 7 inç 57 USD ile bütçeyi aştı, tasarım ajanı 5 inçi denedi, 49 USD ve 14 gün önerildi | Evet |
| 4 | 5 inç onaylandı | Rapor çıkar, sayılar tabloyla aynıdır | Rapor çıktı: DSP02, MCU02, PSU02, TCH01, COM01; 49 / 50 USD; 14 / 30 gün. Gemini gerekçeyi yazdı | Evet |
| 5 | CSV'de DSP02 fiyatı 20'den 23'e çıkarıldı | Toplam 52 USD olur, 4,3 inç 38 USD önerilir | Uygulama açıkken değişiklik algılandı; 5 inç 52 USD ile bütçeyi aştı, 4,3 inç 38 USD önerildi | Evet |
| 6 | "Bütçeyi 30 dolar yap" yazıldı | Uygun çözüm olmadığı ve nedeni söylenir | "Bu istek için en ucuz çözüm 38 USD tutuyor ve 30 USD bütçenizi aşıyor." ve "Daha küçük ekranlar da uymuyor." yazıldı | Evet |
| 7 | Gemini anahtarı tanımlıyken internet kapatılıp baştan denendi | Ajan kurallı çözümleyiciye geçer, akış tamamlanır | Henüz denenmedi | - |

Senaryo 5'ten sonra DSP02 fiyatı yeniden 20 yapıldı.

## Notlar

- Test sırasında terminalden de mesaj gitti. Bu yüzden senaryo 3'ten ve 6'dan önce 4,3 inç tasarım onaylanmış durumdaydı.
- Windows terminalinden yazılan "ı" harfi sohbete bozuk geçti ("onayl�yorum"). Gemini mesajı yine de onay olarak anladı. Tarayıcıdan yazılan mesajlarda sorun görülmedi.

## Ekran görüntüleri

### Senaryo 1: Eksik bilgi soruluyor

![Senaryo 1](ekranlar/senaryo1.jpg)

### Senaryo 2: 4,3 inç: 38 USD, 14 gün

![Senaryo 2](ekranlar/senaryo2.jpg)

### Senaryo 3: 7 inç bütçeyi aşıyor, 5 inç öneriliyor

![Senaryo 3](ekranlar/senaryo3.jpg)

### Senaryo 4: 5 inç onaylandı, rapor çıktı

![Senaryo 4](ekranlar/senaryo4.jpg)

### Senaryo 5: Fiyat değişti, 4,3 inç öneriliyor

![Senaryo 5](ekranlar/senaryo5.jpg)

### Senaryo 6: 30 USD bütçeye uyan çözüm yok

![Senaryo 6](ekranlar/senaryo6.jpg)
