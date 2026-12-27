package hmi;

import java.util.List;

/** Dil modelinden beklenenler. Cevap alınamazsa veya geçersizse istisna atılır; ne yapılacağına ajan karar verir. */
interface DilModeli {

    KuralliCozucu.Anlam anla(String metin) throws Exception;

    /** Soru listesini tek ve doğal bir mesaja çevirir. */
    String soruYaz(List<String> sorular) throws Exception;

    /** Onaylanan tasarımın bilgilerinden 2-3 cümlelik gerekçe yazar. */
    String gerekceYaz(String veriler) throws Exception;
}
