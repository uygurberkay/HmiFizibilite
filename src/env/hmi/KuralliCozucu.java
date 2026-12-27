package hmi;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Kullanıcı cümlesini dil modeli olmadan niyet ve alanlara ayırır. İnternetsiz modda da kullanılır. */
class KuralliCozucu {

    /** niyet: bilgi, onay, ret veya anlasilmadi. Yalnızca söylenen alanlar bulunur. */
    record Anlam(String niyet, Map<String, Object> alanlar) {}

    private static final String SAYI = "(\\d++(?:[.,]\\d++)*+)";
    private static final Pattern EKRAN = desen(SAYI + "\\s*-?\\s*(?:inç|inc|\")");
    private static final Pattern BUTCE = desen(SAYI + "\\s*(?:dolar|usd|\\$)|\\$\\s*" + SAYI + "|bütçe\\w*\\s+" + SAYI + "(?!\\s*(?:inç|inc|gün|hafta|v))");
    private static final Pattern GUN = desen("(\\d+)\\s*gün");
    private static final Pattern HAFTA = desen("(\\d+)\\s*hafta");
    private static final Pattern BESLEME = desen(SAYI + "\\s*(?:volt|v\\b)");
    private static final Pattern EV = desen("\\bev(?:de|im|imde|imiz|ler)?\\b|buzdolab|çamaşır|bulaşık|fırın");
    private static final Pattern ENDUSTRI = desen("fabrika|endüstri|sanayi|makine|üretim|atölye");
    private static final Pattern ISTEMIYOR = desen("istemiyorum|istemem");
    private static final Pattern RET = desen("\\bhayır|\\bolmaz|\\bolmasın|redded|onaylamıyor|onaylamam|değil|vazgeç");
    private static final Pattern ONAY = desen("\\bevet|onaylıyor|\\bonayla\\b|\\bonay\\b|\\btamam|\\buygun|kabul|\\bolur\\b");

    private static Pattern desen(String s) {
        return Pattern.compile(s, Pattern.UNICODE_CHARACTER_CLASS);
    }

    static Anlam coz(String metin) {
        String m = metin.toLowerCase(Locale.forLanguageTag("tr"));
        if (bul(ISTEMIYOR, m)) return new Anlam("ret", Map.of());

        Map<String, Object> alanlar = new LinkedHashMap<>();
        if (bul(EV, m)) alanlar.put("kullanim", "ev");
        else if (bul(ENDUSTRI, m)) alanlar.put("kullanim", "endustriyel");
        sayiEkle(alanlar, "ekran", EKRAN, m, 1);
        sayiEkle(alanlar, "butce", BUTCE, m, 1);
        sayiEkle(alanlar, "sure", GUN, m, 1);
        sayiEkle(alanlar, "sure", HAFTA, m, 7);
        sayiEkle(alanlar, "besleme", BESLEME, m, 1);
        if (m.matches("(?s).*(rs-?\\s?485|modbus).*")) alanlar.put("haberlesme", "RS-485");
        else if (bul(desen("\\bcan\\b"), m)) alanlar.put("haberlesme", "CAN");
        else if (m.matches("(?s).*w[iı]-?\\s?f[iı].*")) alanlar.put("haberlesme", "Wi-Fi");
        else if (m.contains("ethernet")) alanlar.put("haberlesme", "Ethernet");

        String niyet = !alanlar.isEmpty() ? "bilgi" : bul(RET, m) ? "ret" : bul(ONAY, m) ? "onay" : "anlasilmadi";
        return new Anlam(niyet, alanlar);
    }

    private static boolean bul(Pattern p, String m) {
        return p.matcher(m).find();
    }

    /** Alan birden çok kez geçerse son değer alınır: "4,3 değil 7 inç", "4,3 inçten 7 inçe". */
    private static void sayiEkle(Map<String, Object> alanlar, String alan, Pattern p, String m, int carpan) {
        Matcher x = p.matcher(m);
        while (x.find()) {
            for (int i = 1; i <= x.groupCount(); i++) {
                if (x.group(i) == null) continue;
                double d = sayi(x.group(i)) * carpan;
                if (d > 0) alanlar.put(alan, d);
            }
        }
    }

    /** "4,3" ve "4.3" ondalık, "1.500" ise binliktir. */
    private static double sayi(String s) {
        if (s.matches("\\d{1,3}(\\.\\d{3})+(,\\d+)?")) s = s.replace(".", "");
        s = s.replace(',', '.');
        return s.matches("\\d+(\\.\\d+)?") ? Double.parseDouble(s) : 0;
    }
}
