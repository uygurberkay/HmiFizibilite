package hmi;

import cartago.*;

/** Kullanıcı cümlesini ajanın anlayacağı niyet ve alanlara çevirir. Gemini bağlanana kadar kurallı çözümleyici kullanır. */
public class LlmArtifact extends Artifact {

    /** alanlar: [["ekran", 4.3], ["butce", 50]] biçiminde, yalnızca cümlede geçenler. */
    @OPERATION
    void anla(String metin, OpFeedbackParam<String> niyet, OpFeedbackParam<Object[]> alanlar) {
        KuralliCozucu.Anlam a = KuralliCozucu.coz(metin);
        niyet.set(a.niyet());
        alanlar.set(a.alanlar().entrySet().stream()
            .map(e -> new Object[] {e.getKey(), e.getValue()}).toArray());
    }
}
