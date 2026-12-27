# Demo arayüzü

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
- `tasarimlar`: yalnızca son `rev`'in denemeleri. Parça bulunamadıysa işlemci, güç kaynağı, maliyet ve süre `null` olur.
- `POST /mesaj` için `Content-Type: application/json` zorunlu.
- `rapor`: düz metin, satırlar `\n` ile ayrılır.
- `butce_usd`, `sure_limiti_gun` ve `rapor` boş (`null`) olabilir. Listeler boş olabilir.

**Örnek modu:** Uygulamayı çalıştırmadan sayfaya bakmak için. Sayfa `index.html?ornek=1` ile açılırsa sunucuya bağlanmasın. Üstte "Örnek veri" yazısı ve bir "Sonraki sahne" düğmesi göstersin. Sahneler:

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
