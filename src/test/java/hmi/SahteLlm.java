package hmi;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/** AkisTest içinde gerçek Gemini yerine geçer. Her istekte hata verir veya sabit cevap döner. */
public class SahteLlm extends LlmArtifact {

    private boolean bozuk;

    /** durum: "bozuk" veya "calisan" */
    void init(String durum) {
        bozuk = durum.equals("bozuk");
        super.init();
    }

    @Override
    DilModeli modelAc() {
        return new DilModeli() {
            @Override
            public KuralliCozucu.Anlam anla(String metin) throws IOException {
                dene();
                return metin.equals("elli dolarlık yedi inçlik tezgâh ekranı")
                    ? new KuralliCozucu.Anlam("bilgi", Map.of("ekran", 7.0, "butce", 50.0)) : KuralliCozucu.coz(metin);
            }

            @Override
            public String soruYaz(List<String> sorular) throws IOException {
                dene();
                return "Model " + sorular.size() + " soru soruyor.";
            }

            @Override
            public String gerekceYaz(String veriler) throws IOException {
                dene();
                return "Model gerekçesi: " + veriler.lines().filter(s -> s.startsWith("Not")).findFirst().orElse("not yok");
            }

            private void dene() throws IOException {
                if (bozuk) throw new IOException("HTTP 429");
            }
        };
    }
}
