package hmi;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class HesapVeKatalogTest {

    private List<String> satirlar;

    @BeforeEach
    void tabloyuOku() throws IOException {
        satirlar = new ArrayList<>(Files.readAllLines(Path.of("src/test/resources/parcalar.csv")));
    }

    private Katalog.Sonuc coz(double inc, String haberlesme, double butce, int sure) throws IOException {
        Katalog k = Katalog.coz(satirlar);
        Katalog.Parca e = k.ekran(inc);
        return k.sec(inc, CalculationArtifact.minRamKib(e.genislik(), e.yukseklik()),
            CalculationArtifact.minGucW(e.kartYukuW()), haberlesme, butce, sure);
    }

    private void degistir(String eski, String yeni) {
        satirlar.replaceAll(s -> s.replace(eski, yeni));
    }

    @Test
    void ramVeGucSunumdakiDegerlerleAyni() {
        assertEquals(510, CalculationArtifact.minRamKib(480, 272));
        assertEquals(1500, CalculationArtifact.minRamKib(800, 480));
        assertEquals(2400, CalculationArtifact.minRamKib(1024, 600));
        assertEquals(4.48625, CalculationArtifact.minGucW(3.589), 1e-9);
        assertThrows(IllegalArgumentException.class, () -> CalculationArtifact.minRamKib(0, 272));
        assertThrows(IllegalArgumentException.class, () -> CalculationArtifact.minGucW(-1));
    }

    @Test
    void demoSenaryolari() throws IOException {
        assertEquals(new Katalog.Sonuc("uygun", List.of("DSP01", "MCU01", "PSU01", "TCH01", "COM01"), 38, 14),
            coz(4.3, "RS-485", 50, 30));
        assertEquals(new Katalog.Sonuc("uygun", List.of("DSP02", "MCU02", "PSU02", "TCH01", "COM01"), 49, 14),
            coz(5, "RS-485", 50, 30));
        assertEquals(new Katalog.Sonuc("butce_asimi", List.of("DSP03", "MCU03", "PSU02", "TCH01", "COM01"), 57, 21),
            coz(7, "RS-485", 50, 30));
    }

    @Test
    void kucukEkranSirasi() throws IOException {
        Katalog k = Katalog.coz(satirlar);
        assertEquals(5, k.kucukEkran(7));
        assertEquals(4.3, k.kucukEkran(5));
        assertEquals(0, k.kucukEkran(4.3));
        assertEquals(7, k.kucukEkran(10));
    }

    @Test
    void sinirDegerleri() throws IOException {
        assertEquals("uygun", coz(5, "RS-485", 49, 14).durum());
        assertEquals("butce_asimi", coz(5, "RS-485", 48.99, 14).durum());
        assertEquals("sure_asimi", coz(5, "RS-485", 50, 13).durum());
        assertEquals("parca_yok", coz(5, "Ethernet", 50, 30).durum());
        assertNull(Katalog.coz(satirlar).ekran(10));
    }

    @Test
    void ucuzParcaGecikirseSureyeUyanSecilir() throws IOException {
        satirlar.add("MCU04,islemci,,,,,2048,,,10,60");
        assertEquals("MCU02", coz(5, "RS-485", 50, 30).parcalar().get(1));
        assertEquals("MCU04", coz(5, "RS-485", 50, 60).parcalar().get(1));
    }

    @Test
    void stoktakiParcaninSuresiSifirOlabilir() throws IOException {
        satirlar.add("MCU05,islemci,,,,,2048,,,12,0");
        assertEquals("MCU05", coz(5, "RS-485", 50, 30).parcalar().get(1));
    }

    @Test
    void fiyatArtincaButceAsilir() throws IOException {
        degistir(",,,,20,14", ",,,,23,14");
        assertEquals(52, coz(5, "RS-485", 50, 30).maliyetUsd());
        assertEquals("butce_asimi", coz(5, "RS-485", 50, 30).durum());
    }

    @Test
    void bozukTabloSatirNumarasiylaReddedilir() {
        satirlar.set(1, satirlar.get(1).replace("3.589", "abc"));
        assertTrue(assertThrows(IOException.class, () -> Katalog.coz(satirlar)).getMessage().contains("satır 2"));
        satirlar.set(1, "DSP01,ekran,4.3");
        assertThrows(IOException.class, () -> Katalog.coz(satirlar));
        satirlar.set(1, satirlar.get(2));
        assertTrue(assertThrows(IOException.class, () -> Katalog.coz(satirlar)).getMessage().contains("tekrar"));
        assertThrows(IOException.class, () -> Katalog.coz(List.of("id;tip")));
        assertThrows(IOException.class, () -> Katalog.oku(Path.of("yok.csv")));
    }
}
