package hmi;

import cartago.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/** Kullanıcıyla terminalden konuşur. Yazılan her satır ajana mesaj(Metin) sinyali olarak gider. */
public class TerminalArtifact extends Artifact {

    private final BufferedReader girdi = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
    private boolean dinliyor;

    /** Ajan hazır olunca çağırır; daha önce yazılan satırlar kaybolmaz. */
    @OPERATION
    void dinle() {
        if (!dinliyor) {
            dinliyor = true;
            execInternalOp("satirlariOku");
        }
    }

    @OPERATION
    void goster(String metin) {
        System.out.println("\nAsistan: " + virgullu(metin).replace("\n", "\n         "));
    }

    /** Jason ondalığı noktayla yazar: 4.3 -> 4,3. Üç haneli gruplar (2.400) binlik sayılır, değişmez. */
    static String virgullu(String metin) {
        return metin.replaceAll("(?<![\\d.])(\\d+)\\.(\\d{1,2}|\\d{4,})(?![\\d.]\\d|\\d)", "$1,$2");
    }

    @INTERNAL_OPERATION
    void satirlariOku() {
        SatirBekle satir = new SatirBekle();
        while (true) {
            await(satir);
            if (satir.metin == null) return;
            if (!satir.metin.isBlank()) signal("mesaj", satir.metin.trim());
        }
    }

    private class SatirBekle implements IBlockingCmd {
        String metin;

        public void exec() {
            try {
                metin = girdi.readLine();
            } catch (IOException e) {
                metin = null;
            }
        }
    }
}
