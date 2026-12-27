package hmi;

import static org.junit.jupiter.api.Assertions.*;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.List;
import org.junit.jupiter.api.Test;

class UiDurumuTest {

    private final UiDurumu d = new UiDurumu();

    private JsonObject json() {
        return JsonParser.parseString(d.json()).getAsJsonObject();
    }

    @Test
    void sozlesmeAlanlari() {
        assertEquals("{\"asama\":\"bilgi_bekliyor\",\"rev\":0,\"butce_usd\":null,\"sure_limiti_gun\":null,"
            + "\"sohbet\":[],\"olaylar\":[],\"tasarimlar\":[],\"rapor\":null}", d.json());
        d.tasarim(1, 7, 2400, List.of("DSP03", "MCU03", "PSU02", "TCH01", "COM01"), 57, 21, false);
        assertEquals("{\"inc\":7.0,\"islemci\":\"MCU03\",\"guc_kaynagi\":\"PSU02\",\"ram_ihtiyaci_kib\":2400.0,"
            + "\"maliyet_usd\":57.0,\"sure_gun\":21,\"uygun\":false}", json().getAsJsonArray("tasarimlar").get(0).toString());
    }

    @Test
    void yalnizcaSonRevGosterilir() {
        d.kosullar(1, 50, 30);
        d.tasarim(1, 4.3, 510, List.of(), 0, 0, false);
        assertTrue(json().getAsJsonArray("tasarimlar").get(0).getAsJsonObject().get("maliyet_usd").isJsonNull());
        d.kosullar(2, 60, 20);
        assertEquals(0, json().getAsJsonArray("tasarimlar").size());
        d.tasarim(1, 4.3, 510, List.of(), 0, 0, false); // geç kalan eski sonuç
        d.kosullar(1, 50, 30);
        assertEquals(0, json().getAsJsonArray("tasarimlar").size());
        assertEquals(60, json().get("butce_usd").getAsDouble());
    }

    @Test
    void raporYalnizcaOnaydanSonraGorunur() {
        d.rapor("Ekran 5 inç");
        d.asama("tamamlandi");
        assertEquals("Ekran 5 inç", json().get("rapor").getAsString());
        d.asama("tasarim");
        assertTrue(json().get("rapor").isJsonNull());
    }

    @Test
    void ondalikVirgulle() {
        assertEquals("4,3 inç, 4,48625 W, 2.400 KiB, 14 gün. Tamam",
            TerminalArtifact.virgullu("4.3 inç, 4.48625 W, 2.400 KiB, 14 gün. Tamam"));
    }
}
