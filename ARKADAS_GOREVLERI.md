# HMI Fizibilite Asistanı: görev dosyan

## Buradan başla

1. Boş bir klasör aç, adı `HmiFizibilite` olsun. Bu dosyayı içine koy.
2. Klasörü kullandığın yapay zekâ aracında aç. Sohbet kullanıyorsan bu dosyayı ekle.
3. Şunu yaz:

> ARKADAS_GOREVLERI.md dosyasını baştan sona oku. Yalnızca Görev 1'i yap. Bitince "Bitti sayılması için" listesini tek tek kontrol et ve bana sonucu göster. Ben onaylamadan sonraki göreve geçme.

4. Görev bitince aynı mesajı Görev 2, 3 ve 4 için tekrarla.

Java, JaCaMo veya API anahtarı kurmana gerek yok. Bir tarayıcı yeterli.

| Görev | Çıktı | Ne zamana kadar |
|---|---|---|
| 1. Parça tablosu | `data/parcalar.csv` | Pazar gecesi |
| 2. Demo arayüzü | `src/resources/index.html` | Pazartesi 14.00 |
| 3. Senaryo testi | `docs/test_senaryolari.md` | Pazartesi 19.00 |
| 4. README ve sunum | `README.md`, güncel sunum | Pazartesi akşamı |

## Proje ne yapıyor?

Kullanıcı "Fabrika için 4,3 inç ekranlı bir panel istiyorum, bütçem 50 dolar" yazar. Sistem eksik bilgileri sorar, uygun parçaları seçer ve maliyeti hesaplar. İstek bütçeye sığmazsa kendiliğinden başka bir çözüm önerir.

| Terim | Kısa anlamı |
|---|---|
| Ajan | Hedefi olan ve kendi kararını veren program. Bizde üç tane var |
| BDI | Ajanın bildikleri (belief), istekleri (desire) ve uyguladığı planlar (intention) |
| JaCaMo | Ajanları yazdığımız platform. Jason (ajan), CArtAgO (ortam) ve Moise (organizasyon) içerir |
| Artifact | Ajanların kullandığı araç, örneğin parça kataloğu |
| Gemini | Kullanıcının cümlesini anlayan ve rapor metnini yazan dil modeli. Karar vermez |

Üç ajan:

- **Gereksinim ajanı:** eksik bilgiyi sorar, onay alır.
- **Tasarım ajanı:** bellek ve güç ihtiyacını belirler, çözüm çıkmazsa yeni plan yapar.
- **Tedarik ajanı:** parçaları fiyat ve teslim süresine göre seçer.

Projenin ana fikri: **Gemini anlar ve anlatır, ajanlar karar verir, sayılar koddan ve tablodan gelir.**

## Yapay zekâ için kurallar

- Yalnızca istenen görevin dosyalarını oluştur.
- Java, `.asl`, `.jcm` veya Moise dosyası yazma. Bunları ekip arkadaşı yapıyor.
- Bu dosyadaki alan adlarını, dosya yollarını ve sayıları değiştirme. Java tarafı aynı adları kullanıyor.
- Bir şey belirsizse tahmin etme, kullanıcıya sor.
- Kullanıcı bu konuda yeni. Yaptığını kısa ve sade Türkçe ile açıkla.
- Çalıştırmadığın bir şeye "test edildi" deme.

---

## Görev 1: Parça tablosu

`data/parcalar.csv` depoda geçici demo verisiyle hazır. İçeriğin aşağıdakiyle aynı olduğunu kontrol et, gerekirse düzenle:

```csv
id,tip,inc,genislik,yukseklik,kart_yuku_w,ram_kib,cikis_w,haberlesme,fiyat_usd,sure_gun
DSP01,ekran,4.3,480,272,3.589,,,,15,14
DSP02,ekran,5,800,480,5.6,,,,20,14
DSP03,ekran,7,1024,600,7.6,,,,26,21
MCU01,islemci,,,,,1024,,,9,14
MCU02,islemci,,,,,2048,,,13,14
MCU03,islemci,,,,,4096,,,15,21
PSU01,guc,,,,,,5,,6,7
PSU02,guc,,,,,,10,,8,10
TCH01,dokunmatik,,,,,,,,5,10
COM01,haberlesme,,,,,,,RS-485,3,7
COM02,haberlesme,,,,,,,CAN,4,10
COM03,haberlesme,,,,,,,Wi-Fi,4,14
```

`kart_yuku_w`, o ekranla kurulan örnek kartın toplam yüküdür. Tüm değerler demo amaçlıdır, gerçek ürün verisi değildir.

Dosyayı düz metin düzenleyicisinde aç. Türkçe Excel virgül ve noktaları değiştirip dosyayı bozabilir.

**Kontrol hesabı** (haberleşme RS-485, dokunmatik TCH01):

- Gerekli RAM (KiB) = genişlik × yükseklik × 2 bayt × 2 tampon / 1024
- Gerekli güç (W) = `kart_yuku_w` × 1,25
- Teslim süresi = seçilen parçaların en uzun süresi

| Ekran | Gerekli RAM | Gerekli güç | Seçilen parçalar | Toplam | Süre |
|---|---|---|---|---|---|
| 4,3 inç | 510 KiB | 4,49 W | DSP01, MCU01, PSU01, TCH01, COM01 | 38 USD | 14 gün |
| 5 inç | 1.500 KiB | 7,00 W | DSP02, MCU02, PSU02, TCH01, COM01 | 49 USD | 14 gün |
| 7 inç | 2.400 KiB | 9,50 W | DSP03, MCU03, PSU02, TCH01, COM01 | 57 USD | 21 gün |

**Bitti sayılması için:**

- [ ] Dosyada başlık ve 12 parça satırı var, her satırda 11 sütun var.
- [ ] Üç toplam da dosyadan yeniden hesaplandı ve tabloyla aynı çıktı.
- [ ] Dosya UTF-8, ayırıcı virgül, ondalık işareti nokta.

---

## Görev 2: Demo arayüzü

Tek dosya oluştur: `src/resources/index.html`. HTML, CSS ve JavaScript aynı dosyada olsun. Kütüphane, CDN veya internet bağlantısı kullanma.

**Düzen:**

- Sol: **Sohbet.** Mesajlar, yazı kutusu ve Gönder düğmesi. Onay beklenirken Onayla ve Reddet düğmeleri.
- Sağ: **Ajan olayları.** Hangi ajanın ne yaptığı, sırayla. Hatalar kırmızı, başarılar yeşil. Renge ek olarak "Hata" veya "Başarılı" yazısı da olsun.
- Alt: **Tasarım karşılaştırması.** Her tasarım bir sütun: ekran, işlemci, güç kaynağı, RAM ihtiyacı, maliyet / bütçe, teslim süresi, uygun olup olmadığı.
- Rapor geldiğinde en altta görünsün.

Görünüm sade ve açık renkli olsun. Yazılar projeksiyonda okunacak kadar büyük olsun (en az 16 px). Metinler Türkçe olsun.

**Sunucuyla konuşma:**

| İstek | Ne zaman |
|---|---|
| `GET /durum` | Saniyede bir, ekranı güncellemek için |
| `POST /mesaj`, gövde `{"metin":"..."}` | Kullanıcı mesaj gönderdiğinde |

Onayla düğmesi `POST /mesaj` ile `Onaylıyorum`, Reddet düğmesi `Reddediyorum` metnini gönderir. `/mesaj` yanıtının gövdesini kullanma, yeni durum `/durum`dan gelir.

`GET /durum` şu JSON'u döndürür:

```json
{
  "asama": "onay_bekliyor",
  "rev": 2,
  "butce_usd": 50,
  "sure_limiti_gun": 30,
  "sohbet": [
    {"kim": "kullanici", "metin": "Ekranı 7 inç yapalım, bütçe aynı kalsın."},
    {"kim": "asistan", "metin": "7 inç tasarım 57 USD tutuyor. 5 inç seçeneği 49 USD. Onaylıyor musunuz?"}
  ],
  "olaylar": [
    {"ajan": "gereksinim", "tur": "bilgi", "metin": "Ekran 4,3 → 7 inç, Rev 2"},
    {"ajan": "tasarim", "tur": "bilgi", "metin": "En az 2.400 KiB RAM gerekli"},
    {"ajan": "tedarik", "tur": "hata", "metin": "Çözüm yok: bütçe aşımı, 57 USD"},
    {"ajan": "tasarim", "tur": "bilgi", "metin": "Yeni plan: 5 inç denenecek"},
    {"ajan": "tedarik", "tur": "basari", "metin": "Çözüm bulundu: 49 USD"}
  ],
  "tasarimlar": [
    {"inc": 7, "islemci": "MCU03", "guc_kaynagi": "PSU02", "ram_ihtiyaci_kib": 2400, "maliyet_usd": 57, "sure_gun": 21, "uygun": false},
    {"inc": 5, "islemci": "MCU02", "guc_kaynagi": "PSU02", "ram_ihtiyaci_kib": 1500, "maliyet_usd": 49, "sure_gun": 14, "uygun": true}
  ],
  "rapor": null
}
```

- `asama`: `bilgi_bekliyor`, `hesaplaniyor`, `onay_bekliyor` veya `tamamlandi`.
- `kim`: `kullanici` veya `asistan`.
- `ajan`: `gereksinim`, `tasarim` veya `tedarik`.
- `tur`: `bilgi`, `hata` veya `basari`.
- `butce_usd`, `sure_limiti_gun` ve `rapor` boş (`null`) olabilir. Listeler boş olabilir.

**Örnek modu:** Java tarafı hazır olmadan çalışabilmen için gerekli. Sayfa `index.html?ornek=1` ile açılırsa sunucuya bağlanmasın. Üstte "Örnek veri" yazısı ve bir "Sonraki sahne" düğmesi göstersin. Sahneler:

1. Kullanıcı yalnızca "Fabrika için panel istiyorum" yazmış. Asistan ekranı ve bütçeyi soruyor (`bilgi_bekliyor`).
2. 4,3 inç tasarım 38 USD, onay bekleniyor.
3. Yukarıdaki JSON: 7 inç bütçeyi aşıyor, 5 inç öneriliyor.
4. 5 inç onaylanmış, kısa rapor görünüyor (`tamamlandi`).

**Dikkat:**

- Sunucudan gelen metinleri `textContent` ile yaz, `innerHTML` kullanma.
- Saniyede bir güncelleme, kullanıcının yazı kutusuna yazdığını silmesin.
- Sunucuya ulaşılamazsa sayfa bozulmasın, "Bağlantı bekleniyor" yazsın.
- Boş mesaj gönderilmesin. Enter tuşu da mesajı göndersin.

**Bitti sayılması için:**

- [ ] Dosya tarayıcıda `?ornek=1` ile açılıyor, dört sahne de doğru görünüyor.
- [ ] `?ornek=1` olmadan açılınca "Bağlantı bekleniyor" yazıyor.
- [ ] Tarayıcı konsolunda JavaScript kod hatası yok. Sunucu kapalıyken görünen bağlantı hataları normal.
- [ ] Dört sahnenin ekran görüntüsü alındı.

---

## Görev 3: Senaryo testi

Ekip arkadaşın "sistem hazır" dediğinde başla. Aşağıdaki tabloyu `docs/test_senaryolari.md` dosyasına koy, "Gerçek sonuç" ve "Geçti mi?" sütunlarını ekle.

| No | Yapılan | Beklenen |
|---|---|---|
| 1 | "Fabrika için panel istiyorum" yaz | Ekran boyutu ve bütçe sorulur, hesap başlamaz |
| 2 | "4,3 inç, bütçem 50 dolar" yaz ve önerilen 24 V, RS-485, 30 gün koşullarını onayla | 38 USD, 14 gün |
| 3 | "Ekranı 7 inç yapalım" yaz | 57 USD ile bütçe aşılır, 5 inç 49 USD önerilir |
| 4 | 5 inçi onayla | Rapor çıkar, sayılar tabloyla aynıdır |
| 5 | CSV'de DSP02 fiyatını 20'den 23'e çıkar | Toplam 52 USD olur, 4,3 inç 38 USD önerilir |
| 6 | Bütçeyi 30 dolar yap | Uygun çözüm olmadığı ve nedeni söylenir |
| 7 | İnterneti kapatıp baştan dene | Sistem sabit yanıtlarla çalışır |

Senaryo 5'ten sonra fiyatı yeniden 20 yap.

Sistemi kendin çalıştır ve gördüğünü yaz. Yapay zekâ bu sonuçları tahmin edip dolduramaz. Hata bulursan ne yazdığını, ne beklediğini ve ne gördüğünü ekran görüntüsüyle birlikte gönder.

**Bitti sayılması için:**

- [ ] Yedi senaryo da gerçekten denendi.
- [ ] Başarısız olanlar gizlenmedi, ekip arkadaşına iletildi.

---

## Görev 4: README, sunum ve demo

**README.md** kısa olsun: projenin amacı, üç ajan, Gemini'nin rolü, klasör yapısı, demo adımları ve ekip. Kurulum ve çalıştırma komutlarını ekip arkadaşından al, yapay zekâya uydurtma.

**Sunumda güncellenecekler:**

- 2. slayt: "terminalde görür" yerine web arayüzü yaz. Başlıktaki "mevcut karta" ifadesini çıkar, çünkü sistem mevcut kartı bilmiyor.
- 3. slayt: "Terminalde ilk görüşme" başlığını değiştir.
- 5. slayt: `GereksinimPanosu` ve `UiArtifact` satırlarını ekle, dil modelinin Gemini olduğunu belirt.
- 9. slayt: "Örnek terminal raporu" yerine gerçek ekran görüntüsünü koy.
- Moise ve CSV izleme yetişirse birer cümleyle ekle. Yetişmediyse yapılmış gibi yazma.

**Demo kaydı:** Senaryo 1'den 5'e kadar sırayla, 3 dakikayı geçmeyen bir ekran kaydı.

**Bitti sayılması için:**

- [ ] Sunumdaki sayılar gerçek çıktıyla aynı.
- [ ] README'deki komutlar denendi.
- [ ] Kayıt baştan sona izlendi.

---

## Dosyaları nasıl göndereceksin?

GitHub kullanıcı adını ekip arkadaşına gönder. Daveti kabul edince depo sayfasında **Add file > Upload files** ile dosyalarını yükle ve **Create a new branch** seçeneğini işaretle. Dosya yollarını koru. GitHub'da takılırsan dosyaları doğrudan ekip arkadaşına gönder.

Şifre veya API anahtarını depoya ya da yapay zekâ sohbetine koyma.

## Hoca sana sorarsa

Bunları kendi cümlelerinle anlatabilmelisin. Anlamadığını yapay zekâya sor ve kendi kendine tekrar et.

1. **Neden yalnızca Gemini kullanmadınız?** Gemini sayı veya parça uydurabilir. Kararı kurallara göre ajanlar veriyor, gerekçesi de gösterilebiliyor.
2. **Neden üç ajan var?** Her birinin hedefi farklı: gereksinimi netleştirmek, tasarımı kurmak, uygun parçayı bulmak.
3. **Ajanlar nasıl haberleşiyor?** Ortak bilgiyi panodan okuyorlar, istek ve sonuçları birbirlerine mesajla gönderiyorlar.
4. **7 inç istenince ne oluyor?** Maliyet 57 USD çıkıyor, 50 USD bütçeyi aşıyor. Tasarım ajanı yeni plan yapıp 49 USD'lik 5 inç seçeneğini öneriyor.
5. **Senin katkın ne?** Parça verisi, demo arayüzü, senaryo testleri ve sunum.
