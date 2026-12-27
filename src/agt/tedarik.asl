// Koşullara uyan en ucuz parça setini seçer. Bütçe ve süre kesin sınırdır, ajan bunları gevşetmez.

+rev(0) <- .print("hazır").

/* Parça tablosu izlenir; tasarımın yeniden kontrolüne gereksinim ajanı karar verir */

+katalog_surumu(N) : N > 0
    <- !olay("bilgi", "Parça tablosu değişti");
       .send(gereksinim, tell, tablo_degisti(N)).

+katalog_hatasi(Hata)
    <- .concat("Parça tablosu okunamadı, önceki tablo kullanılıyor. ", Hata, T);
       !olay("hata", T).

// Pano beklemesinin nedeni tasarim.asl içindeki tasarla ile aynı.
+!parca_bul(R, I, MinRam, MinGuc)
    <- .wait(rev(N) & N >= R, 5000);
       ?haberlesme(H);
       ?butce(B);
       ?sure(G);
       parca_sec(I, MinRam, MinGuc, H, B, G, Durum, Parcalar, Maliyet, Sure);
       tasarim_yaz(R, I, MinRam, Parcalar, Maliyet, Sure, Durum);
       !bildir(R, Durum, Parcalar, Maliyet, Sure).
-!parca_bul(R, _, _, _)[error_msg(Hata)]
    <- .concat("Parça aranamadı: ", Hata, M);
       !olay("hata", M);
       .send(tasarim, tell, cozum_yok(R, "parca_yok", 0)).

+!bildir(R, "uygun", P, M, S)
    <- .concat("Çözüm bulundu: ", M, " USD, ", S, " gün", T);
       !olay("basari", T);
       +uygun_set_bulundu;
       .send(tasarim, tell, cozum(R, P, M, S)).
+!bildir(R, "sure_asimi", _, _, S)
    <- .concat("Çözüm yok: süre aşımı, ", S, " gün", T);
       !olay("hata", T);
       .send(tasarim, tell, cozum_yok(R, "sure_asimi", S)).
+!bildir(R, "butce_asimi", _, M, _)
    <- .concat("Çözüm yok: bütçe aşımı, ", M, " USD", T);
       !olay("hata", T);
       .send(tasarim, tell, cozum_yok(R, "butce_asimi", M)).
+!bildir(R, "parca_yok", _, _, _)
    <- !olay("hata", "Çözüm yok: uygun parça yok");
       .send(tasarim, tell, cozum_yok(R, "parca_yok", 0)).

// Olay hem terminale hem arayüze yazılır. Tur: "bilgi", "hata", "basari"
+!olay(Tur, Metin)
    <- .print(Metin);
       olay_yaz(Tur, Metin).

{ include("$jacamo/templates/common-cartago.asl") }
// Moise yükümlülüğü: ilk uygun parça seti bulununca yerine gelir (src/org/fizibilite.xml)
+!parca_sec
    <- !olay("bilgi", "Yükümlülük: uygun parça setini bul");
       .wait(uygun_set_bulundu).

{ include("$jacamo/templates/common-moise.asl") }
{ include("$jacamo/templates/org-obedient.asl") }
