# Web arayüzü

Arayüz tek dosyadır: `src/resources/index.html`. Kütüphane veya internet bağlantısı kullanmaz.

- **Sohbet:** mesajlar, yazı kutusu ve onay beklenirken Onayla / Reddet düğmeleri.
- **Ajan olayları:** hangi ajanın ne yaptığı, sırayla.
- **Tasarım karşılaştırması:** her tasarım bir sütun: ekran, işlemci, güç kaynağı, RAM ihtiyacı, maliyet / bütçe, teslim süresi ve sonuç.
- **Rapor:** onaylanan tasarımın özeti ve gerekçesi.

## Sunucuyla konuşma

| İstek | Ne zaman |
|---|---|
| `GET /durum` | Saniyede bir, ekranı güncellemek için |
| `POST /mesaj`, gövde `{"metin":"..."}` | Kullanıcı mesaj gönderdiğinde |

Onayla düğmesi `Onaylıyorum`, Reddet düğmesi `Reddediyorum` metnini gönderir. Yeni durum `/durum` yanıtından okunur.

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

## Örnek modu

`index.html?ornek=1` sunucuya bağlanmadan örnek veri gösterir. "Sonraki sahne" düğmesi dört sahne arasında geçer: eksik bilgi sorusu, 4,3 inç öneri, 7 inçten 5 inçe yeniden planlama ve onaylanan rapor.
