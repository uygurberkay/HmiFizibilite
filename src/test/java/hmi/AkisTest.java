package hmi;

import static org.junit.jupiter.api.Assertions.*;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Uygulamayı gerçek ajanlar ve data/parcalar.csv ile başlatır, terminalden ve arayüzün HTTP adreslerinden konuşur. */
class AkisTest {

    private Process surec;
    private BufferedReader cikti;
    private PrintStream girdi;
    private String adres;
    private Path tablo;

    @TempDir
    Path gecici;

    private void baslat(String jcm) throws Exception {
        tablo = Files.copy(Path.of("data/parcalar.csv"), gecici.resolve("parcalar.csv"));
        new File("log").mkdirs();
        ProcessBuilder uygulama = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
            "-Dhmi.port=0", "-Dhmi.katalog=" + tablo, "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8", "-cp", System.getProperty("java.class.path"),
            "jacamo.infra.JaCaMoLauncher", jcm).redirectErrorStream(true);
        uygulama.environment().remove("GEMINI_API_KEY"); // test her bilgisayarda internetsiz ve aynı çalışsın
        surec = uygulama.start();
        cikti = new BufferedReader(new InputStreamReader(surec.getInputStream(), StandardCharsets.UTF_8));
        girdi = new PrintStream(surec.getOutputStream(), true, StandardCharsets.UTF_8);
        String satir = bekle("Arayüz: http", 40);
        adres = satir.substring(satir.indexOf("http")).trim();
        bekle("Merhaba", 10);
    }

    @AfterEach
    void durdur() {
        surec.destroyForcibly();
    }

    private String bekle(String metin, int saniye) throws Exception {
        StringBuilder okunan = new StringBuilder();
        long son = System.nanoTime() + saniye * 1_000_000_000L;
        while (System.nanoTime() < son) {
            if (!cikti.ready()) {
                Thread.sleep(20);
                continue;
            }
            String s = cikti.readLine();
            if (s == null) break;
            if (s.contains(metin)) return s;
            okunan.append(s).append('\n');
        }
        throw new AssertionError("Beklenen metin gelmedi: " + metin + "\nGelen:\n" + okunan);
    }

    private void yaz(String metin, String beklenen) throws Exception {
        girdi.println(metin);
        bekle(beklenen, 10);
    }

    @Test
    void ilk43IncAkisi() throws Exception {
        baslat("main.jcm");
        yaz("Fabrika için panel istiyorum", "Ekran kaç inç olsun?");
        yaz("4,3 inç, bütçem 50 dolar", "Uygun mu?");
        yaz("evet", "Tasarım hazır: 4,3 inç ekran, 38 USD, 14 gün");
        yaz("onaylıyorum", "DSP01, MCU01, PSU01, TCH01, COM01");
        yaz("bütçeyi 30 dolar yap", "en ucuz çözüm 38 USD tutuyor ve 30 USD bütçenizi aşıyor");
        yaz("bütçem 60 dolar, 10 gün", "Parçalar en erken 14 günde geliyor");
        yaz("20 gün, Ethernet olsun", "uyan parça yok");
        yaz("RS-485 olsun", "Tasarım hazır: 4,3 inç ekran, 38 USD");
    }

    @Test
    void yenidenPlanlama() throws Exception {
        baslat("main.jcm");
        yaz("Fabrika için 4,3 inç, bütçem 50 dolar", "Uygun mu?");
        yaz("evet", "Tasarım hazır: 4,3 inç ekran, 38 USD");
        yaz("Ekranı 7 inç yapalım, bütçe aynı kalsın", "en ucuz çözüm 57 USD tutuyor ve 50 USD bütçenizi aşıyor");
        bekle("Alternatif öneri: 5 inç ekran, 49 USD, 14 gün. Onaylıyor musunuz?", 10);
        yaz("onaylıyorum", "DSP02, MCU02, PSU02, TCH01, COM01");
        bekle("49 / 50 USD", 10);

        yaz("7 inç olsun, bütçem 60 dolar", "Tasarım hazır: 7 inç ekran, 57 USD, 21 gün");
        yaz("20 gün olsun", "Parçalar en erken 21 günde geliyor");
        bekle("Alternatif öneri: 5 inç ekran, 49 USD, 14 gün", 10);
        yaz("bütçem 45 dolar", "Alternatif öneri: 4,3 inç ekran, 38 USD, 14 gün"); // 7 ve 5 inç elenir
        yaz("bütçem 30 dolar", "Daha küçük ekranlar da uymuyor");
    }

    @Test
    void arayuzdenDemo() throws Exception {
        baslat("main.jcm");
        assertTrue(iste("GET", "/", null, null).body().contains("<title>HMI Fizibilite Asistanı</title>"));
        assertEquals(415, iste("POST", "/mesaj", "text/plain", "{\"metin\":\"evet\"}").statusCode());
        assertEquals(400, iste("POST", "/mesaj", "application/json", "{\"metin\":3").statusCode());
        assertEquals(400, iste("POST", "/mesaj", "application/json", "{\"metin\":\"  \"}").statusCode());

        gonder("Fabrika için 4,3 inç, bütçem 50 dolar");
        durumBekle("onay_bekliyor", 0);
        gonder("Onaylıyorum");
        assertEquals(38, tasarim(durumBekle("onay_bekliyor", 1), 0).get("maliyet_usd").getAsDouble());

        gonder("Ekranı 7 inç yapalım, bütçe aynı kalsın");
        JsonObject d = durumBekle("onay_bekliyor", 2);
        assertEquals(2, d.getAsJsonArray("tasarimlar").size());
        assertEquals(7, tasarim(d, 0).get("inc").getAsDouble());
        assertEquals(57, tasarim(d, 0).get("maliyet_usd").getAsDouble());
        assertFalse(tasarim(d, 0).get("uygun").getAsBoolean());
        assertEquals(5, tasarim(d, 1).get("inc").getAsDouble());
        assertEquals("MCU02", tasarim(d, 1).get("islemci").getAsString());
        assertTrue(tasarim(d, 1).get("uygun").getAsBoolean());
        assertTrue(d.get("olaylar").toString().contains(
            "{\"ajan\":\"tedarik\",\"tur\":\"hata\",\"metin\":\"Çözüm yok: bütçe aşımı, 57 USD\"}"));

        gonder("Onaylıyorum");
        assertTrue(durumBekle("tamamlandi", 2).get("rapor").getAsString().contains("Maliyet       49 / 50 USD"));

        yaz("bütçem 60 dolar", "Tasarım hazır: 5 inç"); // terminal ve arayüz aynı konuşmayı paylaşır
        d = durumBekle("onay_bekliyor", 3);
        assertTrue(d.get("sohbet").toString().contains("{\"kim\":\"kullanici\",\"metin\":\"bütçem 60 dolar\"}"));
        assertTrue(d.get("rapor").isJsonNull());
    }

    @Test
    void tabloDegisince() throws Exception {
        baslat("main.jcm");
        yaz("Fabrika için 7 inç, bütçem 50 dolar", "Uygun mu?");
        yaz("evet", "Alternatif öneri: 5 inç ekran, 49 USD");
        yaz("onaylıyorum", "49 / 50 USD");

        tabloda("DSP03,ekran,7,1024,600,7.6,,,,26,", "DSP03,ekran,7,1024,600,7.6,,,,27,"); // onaylı tasarımda yok
        bekle("Tablo değişikliği sonucu etkilemedi", 10);
        assertFalse(durumBekle("tamamlandi", 2).get("rapor").isJsonNull());

        tabloda(",,,,20,14", ",,,,23,14");
        bekle("Parça tablosu değişti. Bu istek için en ucuz çözüm 52 USD tutuyor ve 50 USD bütçenizi aşıyor", 10);
        bekle("Asistan: Alternatif öneri: 4,3 inç ekran, 38 USD", 10);

        tabloda(",,,,23,14", ",,,,yirmi,14");
        bekle("önceki tablo kullanılıyor. CSV satır 3: fiyat_usd sayı değil", 10);
        yaz("bütçem 60 dolar", "Tasarım hazır: 5 inç ekran, 52 USD"); // bozuk tablo yerine son geçerli tablo

        tabloda(",,,,yirmi,14", ",,,,20,14");
        bekle("Parça tablosu değişti. Tasarım hazır: 5 inç ekran, 49 USD", 10);
        yaz("bütçem 20 dolar", "Daha küçük ekranlar da uymuyor");
        tabloda(",,,,27,21", ",,,,28,21");
        bekle("Tablo değişikliği sonucu etkilemedi", 10); // çözümsüzlük aynı, kullanıcıya yinelenmez
    }

    /** Moise: her adımın yükümlülüğü, önceki adım bitince doğar. */
    @Test
    void yukumlulukSirasi() throws Exception {
        baslat("main.jcm");
        bekle("Yükümlülük: gereksinimleri topla", 10);
        yaz("Fabrika için 5 inç, bütçem 30 dolar", "Uygun mu?");
        yaz("evet", "Yükümlülük: sınırları belirle");
        bekle("Yükümlülük: uygun parça setini bul", 10);
        bekle("Daha küçük ekranlar da uymuyor", 10);
        assertFalse(durumBekle("bilgi_bekliyor", 1).get("olaylar").toString().contains("onay al")); // çözüm yok, sıra ilerlemez
        yaz("bütçem 50 dolar", "Yükümlülük: tasarım için onay al");
        durumBekle("onay_bekliyor", 2);
        yaz("onaylıyorum", "Yükümlülük tamam: rapor verildi");
    }

    @Test
    void geminiHataVerince() throws Exception {
        sahteGeminiIle("bozuk");
        yaz("Fabrika için panel istiyorum", "Gemini cevap vermedi, kurallı çözümleyiciye geçildi");
        bekle("Gemini soruyu yazamadı", 10);
        bekle("Ekran kaç inç olsun? Parçalar için en fazla kaç dolar harcayabilirsiniz?", 10);
        yaz("7 inç, bütçem 50 dolar", "Uygun mu?");
        yaz("evet", "Alternatif öneri: 5 inç ekran, 49 USD");
        yaz("onaylıyorum", "49 / 50 USD");
        bekle("Gemini gerekçe yazamadı", 10);
        String rapor = durumBekle("tamamlandi", 1).get("rapor").getAsString();
        assertTrue(rapor.contains("49 / 50 USD") && !rapor.contains("Gerekçe"), rapor);
    }

    @Test
    void geminiCalisinca() throws Exception {
        sahteGeminiIle("calisan");
        yaz("elli dolarlık yedi inçlik tezgâh ekranı", "Model 1 soru soruyor."); // yalnızca kullanım alanı eksik
        yaz("fabrikada", "ekran: 7 inç, bütçe: 50 USD");
        yaz("evet", "Alternatif öneri: 5 inç ekran, 49 USD");
        yaz("onaylıyorum", "49 / 50 USD");
        bekle("Gerekçe: Model gerekçesi: Not: İlk istenen ekran uymadı. Bu istek için en ucuz çözüm 57 USD", 10);
        for (int i = 0; i < 40; i++) {
            if (durumBekle("tamamlandi", 1).get("rapor").getAsString().contains("Gerekçe: Model")) return;
            Thread.sleep(50);
        }
        fail("Gerekçe arayüzdeki rapora eklenmedi");
    }

    /** main.jcm'in aynısı, yalnızca llm artifact'ı değişir. */
    private void sahteGeminiIle(String durum) throws Exception {
        String jcm = Files.readString(Path.of("main.jcm"));
        assertTrue(jcm.contains("hmi.LlmArtifact()"));
        Path dosya = Path.of("build", "sahte-" + durum + ".jcm");
        Files.writeString(dosya, jcm.replace("hmi.LlmArtifact()", "hmi.SahteLlm(\"" + durum + "\")"));
        baslat(dosya.toString());
    }

    private void tabloda(String eski, String yeni) throws Exception {
        String icerik = Files.readString(tablo);
        assertTrue(icerik.contains(eski), eski);
        Files.writeString(tablo, icerik.replace(eski, yeni));
    }

    private HttpResponse<String> iste(String yontem, String yol, String tur, String govde) throws Exception {
        HttpRequest.Builder istek = HttpRequest.newBuilder(URI.create(adres + yol))
            .method(yontem, govde == null ? BodyPublishers.noBody() : BodyPublishers.ofString(govde));
        if (tur != null) istek.header("Content-Type", tur);
        return HttpClient.newHttpClient().send(istek.build(), BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private void gonder(String metin) throws Exception {
        assertEquals(200, iste("POST", "/mesaj", "application/json", "{\"metin\":\"" + metin + "\"}").statusCode());
    }

    private JsonObject durumBekle(String asama, int rev) throws Exception {
        String son = "";
        for (int i = 0; i < 200; i++) {
            son = iste("GET", "/durum", null, null).body();
            JsonObject d = JsonParser.parseString(son).getAsJsonObject();
            if (d.get("asama").getAsString().equals(asama) && d.get("rev").getAsInt() == rev) return d;
            Thread.sleep(50);
        }
        throw new AssertionError("Beklenen durum gelmedi: " + asama + ", rev " + rev + "\nSon durum: " + son);
    }

    private static JsonObject tasarim(JsonObject durum, int sira) {
        return durum.getAsJsonArray("tasarimlar").get(sira).getAsJsonObject();
    }
}
