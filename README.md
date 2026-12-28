# HMI Fizibilite Asistanı

HMI kartının fizibilite aşamasında tasarımcıya destek olan JaCaMo + Gemini uygulaması.
Gemini kullanıcıyı anlar ve metin yazar; kararları üç BDI ajanı kurallarla verir.

**Durum:** Akış tarayıcıda ve terminalde uçtan uca çalışıyor: gereksinim → tasarım → tedarik → öneri → onay → rapor. Bütçe veya süre aşılırsa tasarım ajanı bir küçük ekranı kendisi dener. Uygulama açıkken `data/parcalar.csv` değişirse tasarım kendiliğinden yeniden kontrol edilir. İlk tasarımın adımlarını Moise organizasyonu sıraya koyar. Gemini (`gemini-3.5-flash-lite`) `GEMINI_API_KEY` tanımlıysa kullanılır; anahtar yoksa veya Gemini hata verirse kurallı çözümleyici devreye girer.

## Çalıştırma

Java 21 gerekir. Gradle ayrıca kurulmaz.

| Sistem | Komut |
|---|---|
| macOS / Linux | `./gradlew run` |
| Windows | `gradlew.bat run` |

Testler: `./gradlew test`. `AkisTest` uygulamayı `data/parcalar.csv` ile gerçekten çalıştırır; fiyatlar değişirse beklenen tutarlar da güncellenmelidir.

Üç ajan da `hazır` yazınca tarayıcıda <http://localhost:8080> adresini açın. İsterseniz terminale de yazabilirsiniz, ikisi aynı konuşmayı paylaşır. Port doluysa `main.jcm` içindeki `UiArtifact(8080)` sayısını değiştirin. İlk çalıştırma bağımlılıkları indirir.

## Görevler

- Gemini bağlantısı, parça tablosu, senaryo testleri ve sunum: [ARKADAS_GOREVLERI.md](ARKADAS_GOREVLERI.md)
- Arayüz tarifi: [docs/ARAYUZ.md](docs/ARAYUZ.md)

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
           Tasarım ajanı cozum_yok mesajını gereksinim ajanına da iletir, alternatif varsa ardından yollar.
           alternatif_yok(Rev)   hiçbir küçük ekran da uymadı
           tablo_degisti(Surum)   tedarikten gereksinime; tasarım yeni Rev ile yeniden kontrol edilir
           Neden, parca_sec'in Durum değeridir (metin): "butce_asimi", "sure_asimi", "parca_yok"

Moise:     src/org/fizibilite.xml. Roller: gereksinim_sorumlusu, tasarimci, tedarikci
           Hedef sırası: gereksinim_topla, sinirlari_belirle, parca_sec, onay_al, rapor_ver
           Rev 1'i sinirlari_belirle yükümlülüğü başlatır; sonraki Rev'ler tasarla(Rev) mesajıyla yürür

Kullanıcı: mesaj(Metin) sinyali   (TerminalArtifact ve UiArtifact'ten gelir)
           goster(Metin), dinle   (TerminalArtifact)

Dil:       anla(Metin, -Niyet, -Alanlar)   Niyet: "bilgi", "onay", "ret", "anlasilmadi"
           anla_kuralli(Metin, -Niyet, -Alanlar)   dil modelini kullanmaz
           soru_yaz(Sorular, -Metin), gerekce_yaz(Veriler, -Metin)   model yoksa gerekçe boştur
           Model hata verirse operasyon failed("gemini_hatasi") ile biter, gereksinim ajanı yedeğe geçer
           Alanlar: [["ekran", 4.3], ["butce", 50]]; adlar: kullanim, ekran, butce, sure, besleme, haberlesme

Hesap:     hesapla_ram(Gen, Yuk, -MinRam)
           hesapla_guc(KartYuku, -MinGuc)

Katalog:   katalog_surumu(N)   tablo değiştikçe artar; tablo bozuksa katalog_hatasi(Metin) sinyali gelir, eskisi kullanılır
           ekran_bilgisi(Inc, -Gen, -Yuk, -KartYuku)
           kucuk_ekran(Inc, -KucukInc)   daha küçüğü yoksa 0
           parca_sec(Inc, MinRam, MinGuc, Haberlesme, Butce, Sure, -Durum, -Parcalar, -Maliyet, -SureGun)
           Durum: "uygun", "butce_asimi", "sure_asimi", "parca_yok"   (- ile başlayanlar sonuçtur)

Arayüz:    arayuzu_ac, asama_yaz(Asama), kosullar_yaz(Rev, Butce, Sure), sohbet_yaz(Kim, Metin), rapor_yaz(Metin)
           olay_yaz(Tur, Metin)   Tur: "bilgi", "hata", "basari"
           tasarim_yaz(Rev, Inc, MinRam, Parcalar, Maliyet, Sure, Durum)
           GET /durum, POST /mesaj   (JSON biçimi docs/ARAYUZ.md içinde)
```

## Kurallar

- `main` her zaman çalışır kalır, işler ayrı dalda yapılır.
- Gemini anahtarı `GEMINI_API_KEY` ortam değişkeninden okunur; depoya yazılmaz.
