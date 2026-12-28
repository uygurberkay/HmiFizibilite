
  package hmi;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import org.junit.jupiter.api.Test;

class GeminiIstemcisiTest {

    @Test
    void gecerliYanitCozulur() throws IOException {
        String raw = """
            {
              "steps": [
                {"type": "thought", "content": [{"type": "text", "text": "dusunce"}]},
                {"type": "model_output", "content": [
                  {"type": "text", "text": "{\\"niyet\\":\\"bilgi\\",\\"ekran\\":4.3,\\"butce\\":50}"}
                ]}
              ]
            }
            """;
        String icerik = GeminiIstemcisi.yanitMetniniCikar(raw);
        KuralliCozucu.Anlam anlam = GeminiIstemcisi.anlaYanitiCoz(icerik);
        assertEquals("bilgi", anlam.niyet());
        assertEquals(4.3, anlam.alanlar().get("ekran"));
        assertEquals(50.0, anlam.alanlar().get("butce"));
        assertFalse(anlam.alanlar().containsKey("sure"));
    }

    @Test
    void hataliDegerlerVeBozukJsonHataVerir() {
        assertThrows(IOException.class, () -> GeminiIstemcisi.yanitMetniniCikar(""));
        assertThrows(IOException.class, () -> GeminiIstemcisi.anlaYanitiCoz("{bozuk"));
        assertThrows(IOException.class, () -> GeminiIstemcisi.anlaYanitiCoz(
                "{\"niyet\":\"bilgi\",\"haberlesme\":\"Bluetooth\"}"));
        assertThrows(IOException.class, () -> GeminiIstemcisi.anlaYanitiCoz(
                "{\"niyet\":\"bilgi\",\"ekran\":500}"));
    }

    @Test
    void uydurmaSayiHataVerir() {
        assertDoesNotThrow(() -> GeminiIstemcisi.uydurmaSayiKontrolEt(
                "Ekran: 5 inç, Maliyet: 49 USD, Süre: 14 gün",
                "5 inç ekranlı tasarım 49 USD tutuyor ve 14 günde teslim ediliyor."));
        assertThrows(IOException.class, () -> GeminiIstemcisi.uydurmaSayiKontrolEt(
                "Ekran: 5 inç, Maliyet: 49 USD",
                "5 inç ekran 99 USD tutuyor."));
        assertThrows(IOException.class, () -> GeminiIstemcisi.uydurmaSayiKontrolEt(
                "Ekran: 5 inç, Maliyet: 49 USD", "Maliyet 9 USD.")); // 49'un içindeki 9 sayılmaz
        assertDoesNotThrow(() -> GeminiIstemcisi.uydurmaSayiKontrolEt("Ekran: 4,3 inç", "4.3 inç ekran seçildi."));
    }
}  

