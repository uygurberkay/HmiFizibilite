package hmi;

import cartago.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Parça tablosunu ajanlara açar ve dosyayı izler. Tablo değişince katalog_surumu artar; bozuk kaydedilirse
 * katalog_hatasi sinyali gider ve son geçerli tablo kullanılmaya devam eder.
 */
public class CatalogArtifact extends Artifact {

    private Path dosya;
    private Katalog katalog;

    void init(String dosya) {
        this.dosya = Path.of(System.getProperty("hmi.katalog", dosya)); // testler geçici bir kopya verir
        defineObsProperty("katalog_surumu", 0);
        execInternalOp("izle", icerik());
        try {
            katalog = Katalog.oku(this.dosya);
        } catch (IOException e) {
            // İlk istekte yeniden okunur, hata orada bildirilir.
        }
    }

    @INTERNAL_OPERATION
    void izle(String islenen) {
        String onceki = islenen;
        while (true) {
            await_time(500);
            String simdi = icerik();
            boolean yaziliyor = !Objects.equals(simdi, onceki); // yarım kaydedilmiş dosya okunmasın
            onceki = simdi;
            if (yaziliyor || Objects.equals(simdi, islenen)) continue;
            islenen = simdi;
            try {
                katalog = Katalog.oku(dosya);
                ObsProperty surum = getObsProperty("katalog_surumu");
                surum.updateValue(surum.intValue() + 1);
            } catch (IOException e) {
                signal("katalog_hatasi", e.getMessage());
            }
        }
    }

    private String icerik() {
        try {
            return Files.readString(dosya);
        } catch (IOException e) {
            return "";
        }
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
        if (katalog != null) return katalog;
        try {
            return katalog = Katalog.oku(dosya);
        } catch (IOException e) {
            failed(e.getMessage()); // failed() istisna fırlatır, alttaki satıra ulaşılmaz
            return null;
        }
    }
}
