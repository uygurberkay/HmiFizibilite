package hmi;

import cartago.*;
import java.io.IOException;
import java.nio.file.Path;

/** Parça tablosunu ajanlara açar. Dosya her istekte yeniden okunur, fiyat değişikliği hemen görülür. */
public class CatalogArtifact extends Artifact {

    private Path dosya;

    void init(String dosya) {
        this.dosya = Path.of(dosya);
    }

    @OPERATION
    void ekran_bilgisi(double inc, OpFeedbackParam<Integer> genislik, OpFeedbackParam<Integer> yukseklik,
                       OpFeedbackParam<Double> kartYukuW) {
        Katalog.Parca ekran = katalog().ekran(inc);
        if (ekran == null) {
            failed("Katalogda " + inc + " inç ekran yok");
        }
        genislik.set(ekran.genislik());
        yukseklik.set(ekran.yukseklik());
        kartYukuW.set(ekran.kartYukuW());
    }

    /** Katalogdaki bir küçük ekran boyutu; yoksa 0. */
    @OPERATION
    void kucuk_ekran(double inc, OpFeedbackParam<Double> kucukInc) {
        kucukInc.set(katalog().kucukEkran(inc));
    }

    /** durum: "uygun", "butce_asimi", "sure_asimi" veya "parca_yok". Aşımlarda da en ucuz set döner. */
    @OPERATION
    void parca_sec(double inc, double minRamKib, double minGucW, String haberlesme, double butceUsd,
                   int sureLimitiGun, OpFeedbackParam<String> durum, OpFeedbackParam<Object[]> parcalar,
                   OpFeedbackParam<Double> maliyetUsd, OpFeedbackParam<Integer> sureGun) {
        Katalog.Sonuc s = katalog().sec(inc, minRamKib, minGucW, haberlesme, butceUsd, sureLimitiGun);
        durum.set(s.durum());
        parcalar.set(s.parcalar().toArray());
        maliyetUsd.set(s.maliyetUsd());
        sureGun.set(s.sureGun());
    }

    private Katalog katalog() {
        try {
            return Katalog.oku(dosya);
        } catch (IOException e) {
            failed(e.getMessage()); // failed() istisna fırlatır, alttaki satıra ulaşılmaz
            return null;
        }
    }
}
