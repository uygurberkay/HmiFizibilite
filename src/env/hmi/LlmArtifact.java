package hmi;

import cartago.*;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;

/**
 * Kullanıcı cümlesini ajanın anlayacağı niyet ve alanlara çevirir, soru ve gerekçe metni yazar.
 * Dil modeli hata verirse operasyon "gemini_hatasi" ile başarısız olur; yedeğe geçme kararı ajanındır.
 */
public class LlmArtifact extends Artifact {

    private DilModeli model;

    void init() {
        model = modelAc();
    }

    /** Dil modeli kullanılmayacaksa null döner. Gemini buraya bağlanacak (Görev 2). */
    DilModeli modelAc() {
        String apiKey = System.getenv("GEMINI_API_KEY");
    if (apiKey == null || apiKey.isBlank()) {
        return null;
    }
    return new GeminiIstemcisi(apiKey);
    }

    /** alanlar: [["ekran", 4.3], ["butce", 50]] biçiminde, yalnızca cümlede geçenler. */
    @OPERATION
    void anla(String metin, OpFeedbackParam<String> niyet, OpFeedbackParam<Object[]> alanlar) {
        sonuc(model == null ? KuralliCozucu.coz(metin) : modeleSor(() -> model.anla(metin)), niyet, alanlar);
    }

    /** Dil modelini hiç kullanmaz. */
    @OPERATION
    void anla_kuralli(String metin, OpFeedbackParam<String> niyet, OpFeedbackParam<Object[]> alanlar) {
        sonuc(KuralliCozucu.coz(metin), niyet, alanlar);
    }

    @OPERATION
    void soru_yaz(Object[] sorular, OpFeedbackParam<String> metin) {
        List<String> liste = Arrays.stream(sorular).map(String::valueOf).toList();
        metin.set(model == null ? String.join(" ", liste) : modeleSor(() -> model.soruYaz(liste)));
    }

    /** Dil modeli yoksa metin boş döner. */
    @OPERATION
    void gerekce_yaz(String veriler, OpFeedbackParam<String> metin) {
        metin.set(model == null ? "" : modeleSor(() -> model.gerekceYaz(TerminalArtifact.virgullu(veriler))));
    }

    private static void sonuc(KuralliCozucu.Anlam a, OpFeedbackParam<String> niyet, OpFeedbackParam<Object[]> alanlar) {
        niyet.set(a.niyet());
        alanlar.set(a.alanlar().entrySet().stream()
            .map(e -> new Object[] {e.getKey(), e.getValue()}).toArray());
    }

    private <T> T modeleSor(Callable<T> istek) {
        String hata;
        try {
            T cevap = istek.call();
            if (cevap != null && !(cevap instanceof String s && s.isBlank())) return cevap;
            hata = "boş cevap";
        } catch (IOException e) {
            hata = e.toString();
        } catch (Exception e) {
            hata = e.getClass().getSimpleName(); // mesajı yazılmaz: geçersiz başlık hatası API anahtarını içerebilir
        }
        System.out.println("[llm] Gemini hatası: " + hata);
        failed("gemini_hatasi"); // istisna fırlatır, alttaki satıra ulaşılmaz
        return null;
    }
}
