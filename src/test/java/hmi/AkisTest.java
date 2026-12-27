package hmi;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Uygulamayı gerçek ajanlar ve data/parcalar.csv ile başlatır, terminalden konuşur. */
class AkisTest {

    private Process surec;
    private BufferedReader cikti;
    private PrintStream girdi;

    @BeforeEach
    void baslat() throws Exception {
        new File("log").mkdirs();
        ProcessBuilder uygulama = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
            "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8", "-cp", System.getProperty("java.class.path"),
            "jacamo.infra.JaCaMoLauncher", "main.jcm").redirectErrorStream(true);
        uygulama.environment().remove("GEMINI_API_KEY"); // test her bilgisayarda internetsiz ve aynı çalışsın
        surec = uygulama.start();
        cikti = new BufferedReader(new InputStreamReader(surec.getInputStream(), StandardCharsets.UTF_8));
        girdi = new PrintStream(surec.getOutputStream(), true, StandardCharsets.UTF_8);
        bekle("Merhaba", 40);
    }

    @AfterEach
    void durdur() {
        surec.destroyForcibly();
    }

    private void bekle(String metin, int saniye) throws Exception {
        StringBuilder okunan = new StringBuilder();
        long son = System.nanoTime() + saniye * 1_000_000_000L;
        while (System.nanoTime() < son) {
            if (!cikti.ready()) {
                Thread.sleep(20);
                continue;
            }
            String s = cikti.readLine();
            if (s == null) break;
            if (s.contains(metin)) return;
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
        yaz("bütçem 30 dolar", "Uygun daha küçük ekran da bulunamadı");
    }
}
