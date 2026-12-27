package hmi;

import cartago.*;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Demo sayfasını sunar. Sayfadan yazılan her mesaj, terminaldeki gibi mesaj(Metin) sinyali olur.
 * Sunucu yalnızca bu bilgisayardan açılır.
 */
public class UiArtifact extends Artifact {

    private static final int EN_UZUN_ISTEK = 10_000;

    private final UiDurumu durum = new UiDurumu();
    private final BlockingQueue<String> gelenler = new LinkedBlockingQueue<>();
    private int port;
    private boolean acik;

    void init(int port) {
        this.port = Integer.getInteger("hmi.port", port); // testler 0 verir: boş bir port seçilir
    }

    /** Ajan hazır olunca çağırır. Port doluysa uygulama terminalden çalışmaya devam eder. */
    @OPERATION
    void arayuzu_ac() {
        if (acik) return;
        try {
            HttpServer sunucu = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), port), 0);
            sunucu.createContext("/", this::karsila);
            sunucu.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
            sunucu.start();
            acik = true;
            System.out.println("\nArayüz: http://localhost:" + sunucu.getAddress().getPort());
            execInternalOp("mesajlariIlet");
        } catch (IOException e) {
            System.out.println("\nArayüz açılamadı (port " + port + ": " + e.getMessage() + "). Terminalden devam edebilirsiniz.");
        }
    }

    /** asama: gereksinim.asl içindeki asama(A) değerleri */
    @OPERATION
    void asama_yaz(String asama) {
        durum.asama(asama);
    }

    @OPERATION
    void kosullar_yaz(int rev, double butceUsd, int sureLimitiGun) {
        durum.kosullar(rev, butceUsd, sureLimitiGun);
    }

    /** kim: "kullanici" veya "asistan" */
    @OPERATION
    void sohbet_yaz(String kim, String metin) {
        durum.mesaj(kim, kim.equals("asistan") ? TerminalArtifact.virgullu(metin) : metin);
    }

    /** tur: "bilgi", "hata" veya "basari". Ajanın adı çağırandan alınır. */
    @OPERATION
    void olay_yaz(String tur, String metin) {
        durum.olay(getCurrentOpAgentId().getAgentName(), tur, TerminalArtifact.virgullu(metin));
    }

    @OPERATION
    void tasarim_yaz(int rev, double inc, double minRamKib, Object[] parcalar, double maliyetUsd, int sureGun,
                     String sonuc) {
        durum.tasarim(rev, inc, minRamKib, Arrays.stream(parcalar).map(String::valueOf).toList(), maliyetUsd, sureGun,
            sonuc.equals("uygun"));
    }

    @OPERATION
    void rapor_yaz(String metin) {
        durum.rapor(TerminalArtifact.virgullu(metin));
    }

    @INTERNAL_OPERATION
    void mesajlariIlet() {
        MesajBekle bekle = new MesajBekle();
        while (true) {
            await(bekle);
            signal("mesaj", bekle.metin);
        }
    }

    private class MesajBekle implements IBlockingCmd {
        String metin;

        public void exec() {
            try {
                metin = gelenler.take();
            } catch (InterruptedException e) {
                throw new IllegalStateException(e);
            }
        }
    }

    /* HTTP */

    private void karsila(HttpExchange istek) throws IOException {
        try (istek) {
            String yol = istek.getRequestMethod() + " " + istek.getRequestURI().getPath();
            if (!yerel(istek)) {
                yanitla(istek, 403, "text/plain", "Yalnızca localhost".getBytes(StandardCharsets.UTF_8));
            } else if (yol.equals("GET /")) {
                try (InputStream sayfa = UiArtifact.class.getResourceAsStream("/index.html")) {
                    yanitla(istek, 200, "text/html", sayfa.readAllBytes());
                }
            } else if (yol.equals("GET /durum")) {
                yanitla(istek, 200, "application/json", durum.json().getBytes(StandardCharsets.UTF_8));
            } else if (yol.equals("POST /mesaj")) {
                yanitla(istek, mesajAl(istek), "text/plain", new byte[0]);
            } else {
                yanitla(istek, 404, "text/plain", new byte[0]);
            }
        }
    }

    // Başka bir web sitesi, açık tarayıcı üzerinden ajanlara ulaşamasın.
    private static boolean yerel(HttpExchange istek) {
        String host = istek.getRequestHeaders().getFirst("Host");
        return host != null && Set.of("localhost", "127.0.0.1").contains(host.replaceFirst(":\\d+$", ""));
    }

    /** HTTP durum kodunu döndürür. JSON türü zorunlu: tarayıcı, başka sitelerin bu türü göndermesine izin vermez. */
    private int mesajAl(HttpExchange istek) throws IOException {
        String tur = istek.getRequestHeaders().getFirst("Content-Type");
        if (tur == null || !tur.startsWith("application/json")) return 415;
        byte[] govde = istek.getRequestBody().readNBytes(EN_UZUN_ISTEK + 1);
        if (govde.length > EN_UZUN_ISTEK) return 413;
        String metin;
        try {
            metin = JsonParser.parseString(new String(govde, StandardCharsets.UTF_8))
                .getAsJsonObject().getAsJsonPrimitive("metin").getAsString().trim();
        } catch (JsonParseException | IllegalStateException | ClassCastException | NullPointerException e) {
            return 400;
        }
        if (metin.isEmpty()) return 400;
        gelenler.add(metin);
        return 200;
    }

    private static void yanitla(HttpExchange istek, int kod, String tur, byte[] govde) throws IOException {
        istek.getResponseHeaders().set("Content-Type", tur + "; charset=utf-8");
        istek.sendResponseHeaders(kod, govde.length == 0 ? -1 : govde.length);
        if (govde.length > 0) istek.getResponseBody().write(govde);
    }
}
