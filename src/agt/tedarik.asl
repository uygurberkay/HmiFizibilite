// Koşullara uyan en ucuz parça setini seçer. Bütçe ve süre kesin sınırdır, ajan bunları gevşetmez.

+rev(0) <- .print("hazır").

// Pano beklemesinin nedeni tasarim.asl içindeki tasarla ile aynı.
+!parca_bul(R, I, MinRam, MinGuc)
    <- .wait(rev(N) & N >= R, 5000);
       ?haberlesme(H);
       ?butce(B);
       ?sure(G);
       parca_sec(I, MinRam, MinGuc, H, B, G, Durum, Parcalar, Maliyet, Sure);
       !bildir(R, Durum, Parcalar, Maliyet, Sure).
-!parca_bul(R, _, _, _)[error_msg(Hata)]
    <- .print("Parça aranamadı: ", Hata);
       .send(tasarim, tell, cozum_yok(R, "parca_yok", 0)).

+!bildir(R, "uygun", P, M, S)
    <- .print("Çözüm bulundu: ", M, " USD, ", S, " gün");
       .send(tasarim, tell, cozum(R, P, M, S)).
+!bildir(R, "sure_asimi", _, _, S)
    <- .print("Çözüm yok: süre aşımı, ", S, " gün");
       .send(tasarim, tell, cozum_yok(R, "sure_asimi", S)).
+!bildir(R, Neden, _, M, _)
    <- .print("Çözüm yok: ", Neden, ", ", M, " USD");
       .send(tasarim, tell, cozum_yok(R, Neden, M)).

{ include("$jacamo/templates/common-cartago.asl") }
{ include("$jacamo/templates/common-moise.asl") }
