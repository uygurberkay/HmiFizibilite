package hmi;

import cartago.*;

/** Görüntü belleği ve güç kaynağı alt sınırlarını hesaplar. */
public class CalculationArtifact extends Artifact {

    /** RGB565 (piksel başına 2 bayt) ve çift görüntü tamponu, KiB olarak yukarı yuvarlanır. */
    static int minRamKib(int genislik, int yukseklik) {
        if (genislik <= 0 || yukseklik <= 0) {
            throw new IllegalArgumentException("Çözünürlük pozitif olmalı");
        }
        return (int) Math.ceil(genislik * (double) yukseklik * 2 * 2 / 1024);
    }

    /** Kart yüküne %25 pay ekler. */
    static double minGucW(double kartYukuW) {
        if (!(kartYukuW > 0)) {
            throw new IllegalArgumentException("Kart yükü pozitif olmalı");
        }
        return kartYukuW * 1.25;
    }

    @OPERATION
    void hesapla_ram(int genislik, int yukseklik, OpFeedbackParam<Integer> minRamKib) {
        try {
            minRamKib.set(minRamKib(genislik, yukseklik));
        } catch (IllegalArgumentException e) {
            failed(e.getMessage());
        }
    }

    @OPERATION
    void hesapla_guc(double kartYukuW, OpFeedbackParam<Double> minGucW) {
        try {
            minGucW.set(minGucW(kartYukuW));
        } catch (IllegalArgumentException e) {
            failed(e.getMessage());
        }
    }
}
