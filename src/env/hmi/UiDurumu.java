package hmi;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Arayüzün gösterdiği son durum. JSON biçimi docs/ARAYUZ.md içinde. Ajanlar ve HTTP istekleri aynı anda kullanır. */
class UiDurumu {

    record Mesaj(String kim, String metin) {}
    record Olay(String ajan, String tur, String metin) {}
    record Tasarim(double inc, String islemci, String gucKaynagi, double ramIhtiyaciKib,
                   Double maliyetUsd, Integer sureGun, boolean uygun) {}
    private record Durum(String asama, int rev, Double butceUsd, Integer sureLimitiGun, List<Mesaj> sohbet,
                         List<Olay> olaylar, List<Tasarim> tasarimlar, String rapor) {}

    /** Gereksinim ajanının aşamaları -> sayfanın aşamaları */
    private static final Map<String, String> ASAMALAR = Map.of(
        "bilgi", "bilgi_bekliyor", "kosul_onayi", "onay_bekliyor", "tasarim", "hesaplaniyor",
        "oneri_onayi", "onay_bekliyor", "tamamlandi", "tamamlandi", "cozum_yok", "bilgi_bekliyor");

    private static final Gson GSON = new GsonBuilder().serializeNulls()
        .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES).create();

    private String asama = "bilgi_bekliyor";
    private int rev;
    private Double butce;
    private Integer sureLimiti;
    private String rapor;
    private final List<Mesaj> sohbet = new ArrayList<>();
    private final List<Olay> olaylar = new ArrayList<>();
    private final List<Tasarim> tasarimlar = new ArrayList<>();

    synchronized void asama(String ajanAsamasi) {
        asama = ASAMALAR.get(ajanAsamasi);
    }

    synchronized void kosullar(int r, double butce, int sureLimiti) {
        if (eski(r)) return;
        this.butce = butce;
        this.sureLimiti = sureLimiti;
    }

    synchronized void mesaj(String kim, String metin) {
        sohbet.add(new Mesaj(kim, metin));
    }

    synchronized void olay(String ajan, String tur, String metin) {
        olaylar.add(new Olay(ajan, tur, metin));
    }

    /** parcalar: parca_sec sırasıyla ekran, işlemci, güç kaynağı, ...; parça bulunamadıysa boş. */
    synchronized void tasarim(int r, double inc, double ramKib, List<String> parcalar, double maliyet, int sure,
                              boolean uygun) {
        if (eski(r)) return;
        boolean bos = parcalar.isEmpty();
        tasarimlar.add(new Tasarim(inc, bos ? null : parcalar.get(1), bos ? null : parcalar.get(2), ramKib,
            bos ? null : maliyet, bos ? null : sure, uygun));
    }

    synchronized void rapor(String metin) {
        rapor = metin;
    }

    synchronized String json() {
        return GSON.toJson(new Durum(asama, rev, butce, sureLimiti, sohbet, olaylar, tasarimlar,
            asama.equals("tamamlandi") ? rapor : null)); // koşullar değişince eski rapor gizlenir
    }

    /** Tablo yalnızca son rev'i gösterir: yeni rev'in ilk bilgisi eskileri siler, geç kalan eski bilgi atlanır. */
    private boolean eski(int r) {
        if (r > rev) {
            rev = r;
            tasarimlar.clear();
        }
        return r < rev;
    }
}
