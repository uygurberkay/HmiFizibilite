// RAM ve güç sınırlarını belirler, tedarik ajanından parça ister, sonucu gereksinim ajanına iletir.
//
// istek(Rev, Inc): tedarik ajanından cevabı beklenen son istek.

+rev(0) <- .print("hazır").

// Mesaj, panodaki değişiklikten önce ulaşabilir; pano en az bu rev'e gelene kadar beklenir.
+!tasarla(R)
    <- .wait(rev(N) & N >= R, 5000);
       !parca_iste(R).
-!tasarla(R)
    <- .print("Pano rev ", R, " değerine ulaşmadı, istek bırakıldı.").

+!parca_iste(R) : rev(R) & ekran(I)
    <- ekran_bilgisi(I, Genislik, Yukseklik, KartYuku);
       hesapla_ram(Genislik, Yukseklik, MinRam);
       hesapla_guc(KartYuku, MinGuc);
       .print(I, " inç için en az ", MinRam, " KiB RAM ve ", MinGuc, " W güç gerekli");
       -+istek(R, I);
       .send(tedarik, achieve, parca_bul(R, I, MinRam, MinGuc)).
+!parca_iste(R)
    <- .print("Eski istek atlandı, rev ", R).
-!parca_iste(R)[error_msg(Hata)]
    <- .print("Tasarım yapılamadı: ", Hata);
       .send(gereksinim, tell, cozum_yok(R, "parca_yok", 0)).

/* Tedarik ajanından gelen sonuçlar; aynı mesaj yeniden gelebilsin diye belief silinir */

@cozum[atomic]
+cozum(R, P, M, S)[source(tedarik)]
    <- .abolish(cozum(_, _, _, _));
       !ilet(R, P, M, S).

+!ilet(R, P, M, S) : istek(R, I)
    <- .send(gereksinim, tell, oneri(R, I, P, M, S)).
+!ilet(R, _, _, _)
    <- .print("Eski çözüm yok sayıldı, rev ", R).

@cozum_yok[atomic]
+cozum_yok(R, Neden, D)[source(tedarik)]
    <- .abolish(cozum_yok(_, _, _));
       !cozumsuz(R, Neden, D).

+!cozumsuz(R, Neden, D) : istek(R, _)
    <- .send(gereksinim, tell, cozum_yok(R, Neden, D)).
+!cozumsuz(R, _, _)
    <- .print("Eski çözüm yok sayıldı, rev ", R).

{ include("$jacamo/templates/common-cartago.asl") }
{ include("$jacamo/templates/common-moise.asl") }
