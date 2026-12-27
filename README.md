# HMI Fizibilite Asistanı

HMI kartının fizibilite aşamasında tasarımcıya destek olan JaCaMo + Gemini uygulaması.
Gemini kullanıcıyı anlar ve metin yazar; kararları üç BDI ajanı kurallarla verir.

**Durum:** İskelet. Üç ajan başlıyor ve ortak panoyu izliyor. Ajan planları, Gemini, katalog ve arayüz henüz yok.

## Çalıştırma

Java 21 gerekir. Gradle ayrıca kurulmaz.

| Sistem | Komut |
|---|---|
| macOS / Linux | `./gradlew run` |
| Windows | `gradlew.bat run` |

Üç ajan da `hazır` yazmalı. İlk çalıştırma bağımlılıkları indirir.

## Görevler

Arayüz, parça tablosu, test ve sunum: [ARKADAS_GOREVLERI.md](ARKADAS_GOREVLERI.md)

## Ortak sözleşme

Bu adlar iki tarafın haberi olmadan değişmez.

```text
Pano:      ekran(Inc), butce(Usd), sure(Gun), besleme(V), haberlesme(Tip), rev(N)

Mesajlar:  tasarla(Rev)
           parca_bul(Rev, Inc, MinRam, MinGuc)
           cozum(Rev, Parcalar, Maliyet, Sure)
           cozum_yok(Rev, Neden, Deger)
           oneri(Rev, Inc, Parcalar, Maliyet, Sure)
           alternatif(Rev, Inc, Parcalar, Maliyet, Sure)

Arayüz:    GET /durum, POST /mesaj   (JSON biçimi görev dosyasında)
```

## Kurallar

- `main` her zaman çalışır kalır, işler ayrı dalda yapılır.
- Gemini anahtarı `GEMINI_API_KEY` ortam değişkeninden okunacak; depoya yazılmaz.
