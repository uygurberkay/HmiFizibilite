package hmi;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import org.junit.jupiter.api.Test;

class KuralliCozucuTest {

    private static void bilgi(String metin, Map<String, Object> alanlar) {
        assertEquals(new KuralliCozucu.Anlam("bilgi", alanlar), KuralliCozucu.coz(metin), metin);
    }

    private static void niyet(String beklenen, String... metinler) {
        for (String m : metinler) assertEquals(new KuralliCozucu.Anlam(beklenen, Map.of()), KuralliCozucu.coz(m), m);
    }

    @Test
    void demoCumleleri() {
        bilgi("Fabrikadaki makine için bir kontrol paneli istiyorum.", Map.of("kullanim", "endustriyel"));
        bilgi("4,3 inç dokunmatik TFT ekran istiyorum. Bütçem 50 dolar.", Map.of("ekran", 4.3, "butce", 50.0));
        bilgi("Ekranı 7 inç yapalım, bütçe aynı kalsın.", Map.of("ekran", 7.0));
        bilgi("Bütçeyi 30 dolar yap", Map.of("butce", 30.0));
    }

    @Test
    void digerAlanlar() {
        bilgi("CAN olsun, 2 hafta, 12 V", Map.of("haberlesme", "CAN", "sure", 14.0, "besleme", 12.0));
        bilgi("WIFI ve 20 gün", Map.of("haberlesme", "Wi-Fi", "sure", 20.0));
        bilgi("Evde kullanacağım", Map.of("kullanim", "ev"));
        bilgi("Çamaşır makinesi için", Map.of("kullanim", "ev"));
        bilgi("bütçem 1.500 USD", Map.of("butce", 1500.0));
        bilgi("bütçem 5 inç ekrana yeter mi", Map.of("ekran", 5.0));
        bilgi("bütçe 4,3 inç için yeterli mi", Map.of("ekran", 4.3));
        bilgi("4,3 inç değil 7 inç olsun", Map.of("ekran", 7.0));
        bilgi("evet ama bütçe 60", Map.of("butce", 60.0));
    }

    @Test
    void onayVeRet() {
        niyet("onay", "Evet", "Onaylıyorum", "tamam", "Uygun", "olur");
        niyet("ret", "Hayır", "Onaylamıyorum", "uygun değil", "Reddediyorum", "7 inç istemiyorum");
        niyet("anlasilmadi", "merhaba", "0 dolar", "50");
    }
}
