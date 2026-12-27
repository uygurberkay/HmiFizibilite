package hmi;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/** Parça tablosunu okur ve koşullara uyan en ucuz seti seçer. JaCaMo'dan bağımsızdır. */
class Katalog {

    static final String BASLIK =
        "id,tip,inc,genislik,yukseklik,kart_yuku_w,ram_kib,cikis_w,haberlesme,fiyat_usd,sure_gun";
    static final Set<String> TIPLER = Set.of("ekran", "islemci", "guc", "dokunmatik", "haberlesme");

    /** Parçanın tipine ait olmayan sayısal alanlar 0, haberlesme boş metindir. */
    record Parca(String id, String tip, double inc, int genislik, int yukseklik, double kartYukuW,
                 int ramKib, double cikisW, String haberlesme, double fiyatUsd, int sureGun) {}

    /** durum: uygun, butce_asimi, sure_asimi veya parca_yok (bu durumda parça listesi boştur). */
    record Sonuc(String durum, List<String> parcalar, double maliyetUsd, int sureGun) {}

    final List<Parca> parcalar;

    private Katalog(List<Parca> parcalar) {
        this.parcalar = parcalar;
    }

    static Katalog oku(Path dosya) throws IOException {
        try {
            return coz(Files.readAllLines(dosya));
        } catch (NoSuchFileException e) {
            throw new IOException("Parça tablosu bulunamadı: " + dosya, e);
        }
    }

    // shortcut: tırnaklı alan desteklenmez, bir değerde virgül gerekirse CSV kütüphanesine geçilmeli
    static Katalog coz(List<String> satirlar) throws IOException {
        if (satirlar.isEmpty() || !satirlar.get(0).replace("\uFEFF", "").trim().equals(BASLIK)) {
            throw new IOException("CSV başlığı şu olmalı: " + BASLIK);
        }
        List<Parca> parcalar = new ArrayList<>();
        Set<String> idler = new HashSet<>();
        for (int i = 1; i < satirlar.size(); i++) {
            if (satirlar.get(i).isBlank()) continue;
            Parca p;
            try {
                p = satir(satirlar.get(i).split(",", -1));
            } catch (IllegalArgumentException e) {
                throw new IOException("CSV satır " + (i + 1) + ": " + e.getMessage(), e);
            }
            if (!idler.add(p.id())) {
                throw new IOException("CSV satır " + (i + 1) + ": tekrar eden id " + p.id());
            }
            parcalar.add(p);
        }
        return new Katalog(parcalar);
    }

    private static Parca satir(String[] s) {
        if (s.length != 11) throw new IllegalArgumentException("11 sütun beklenirken " + s.length + " bulundu");
        String tip = s[1].trim();
        if (s[0].isBlank()) throw new IllegalArgumentException("id boş");
        if (!TIPLER.contains(tip)) throw new IllegalArgumentException("bilinmeyen tip '" + tip + "'");
        boolean ekran = tip.equals("ekran");
        String haberlesme = s[8].trim();
        if (tip.equals("haberlesme") && haberlesme.isEmpty()) throw new IllegalArgumentException("haberlesme boş");
        return new Parca(s[0].trim(), tip,
            sayi(s[2], "inc", ekran), (int) sayi(s[3], "genislik", ekran), (int) sayi(s[4], "yukseklik", ekran),
            sayi(s[5], "kart_yuku_w", ekran), (int) sayi(s[6], "ram_kib", tip.equals("islemci")),
            sayi(s[7], "cikis_w", tip.equals("guc")), haberlesme,
            sayi(s[9], "fiyat_usd", true), s[10].trim().equals("0") ? 0 : (int) sayi(s[10], "sure_gun", true)); // 0 gün: stokta
    }

    private static double sayi(String metin, String alan, boolean zorunlu) {
        if (metin.isBlank() && !zorunlu) return 0;
        double d;
        try {
            d = Double.parseDouble(metin.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(alan + " sayı değil: '" + metin + "'");
        }
        if (!(d > 0) || Double.isInfinite(d)) throw new IllegalArgumentException(alan + " pozitif olmalı");
        return d;
    }

    /** O boyutta ekran yoksa null döner. */
    Parca ekran(double inc) {
        return enUcuz(p -> p.tip().equals("ekran") && p.inc() == inc);
    }

    /** Verilen boyuttan küçük en büyük ekran; yoksa 0. */
    double kucukEkran(double inc) {
        return parcalar.stream().filter(p -> p.tip().equals("ekran") && p.inc() < inc)
            .mapToDouble(Parca::inc).max().orElse(0);
    }

    Sonuc sec(double inc, double minRamKib, double minGucW, String haberlesme, double butceUsd, int sureLimitiGun) {
        List<Predicate<Parca>> kosullar = List.of(
            p -> p.tip().equals("ekran") && p.inc() == inc,
            p -> p.tip().equals("islemci") && p.ramKib() >= minRamKib,
            p -> p.tip().equals("guc") && p.cikisW() >= minGucW,
            p -> p.tip().equals("dokunmatik"),
            p -> p.tip().equals("haberlesme") && p.haberlesme().equalsIgnoreCase(haberlesme));

        // Fiyatlar toplandığı ve süre en uzun parçaya baktığı için her tipin en ucuzu, setin de en ucuzudur.
        List<Parca> set = enUcuzSet(kosullar, sureLimitiGun);
        boolean sureUygun = set != null;
        if (!sureUygun) set = enUcuzSet(kosullar, Integer.MAX_VALUE);
        if (set == null) return new Sonuc("parca_yok", List.of(), 0, 0);

        double maliyet = Math.round(set.stream().mapToDouble(Parca::fiyatUsd).sum() * 100) / 100.0;
        int sure = set.stream().mapToInt(Parca::sureGun).max().getAsInt();
        String durum = !sureUygun ? "sure_asimi" : maliyet > butceUsd ? "butce_asimi" : "uygun";
        return new Sonuc(durum, set.stream().map(Parca::id).toList(), maliyet, sure);
    }

    private List<Parca> enUcuzSet(List<Predicate<Parca>> kosullar, int sureLimitiGun) {
        List<Parca> set = new ArrayList<>();
        for (Predicate<Parca> kosul : kosullar) {
            Parca p = enUcuz(kosul.and(x -> x.sureGun() <= sureLimitiGun));
            if (p == null) return null;
            set.add(p);
        }
        return set;
    }

    private Parca enUcuz(Predicate<Parca> kosul) {
        return parcalar.stream().filter(kosul)
            .min(Comparator.comparingDouble(Parca::fiyatUsd).thenComparingInt(Parca::sureGun).thenComparing(Parca::id))
            .orElse(null);
    }
}
