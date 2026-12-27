// RAM ve güç sınırlarını belirler, tedarik ajanından parça ister, sonucu gereksinim ajanına iletir.
// Çözüm çıkmazsa yeniden planlar: bir küçük ekranı dener. Bütçe ve süreyi kendisi gevşetmez.
//
// istenen(Rev, Inc): kullanıcının istediği ekran.
// istek(Rev, Inc): tedarik ajanından cevabı beklenen son ekran; yeniden planlamada küçülür.

+rev(0) <- .print("hazır").

// Mesaj, panodaki değişiklikten önce ulaşabilir; pano en az bu rev'e gelene kadar beklenir.
+!tasarla(R)
    <- .wait(rev(N) & N >= R, 5000);
       !ilk_tasarim(R).
-!tasarla(R)
    <- .print("Pano rev ", R, " değerine ulaşmadı, istek bırakıldı.").

+!ilk_tasarim(R) : rev(R) & ekran(I)
    <- -+istenen(R, I);
       !parca_iste(R, I).
+!ilk_tasarim(R)
    <- .print("Eski istek atlandı, rev ", R).

+!parca_iste(R, I) : rev(R)
    <- -+istek(R, I);
       ekran_bilgisi(I, Genislik, Yukseklik, KartYuku);
       hesapla_ram(Genislik, Yukseklik, MinRam);
       hesapla_guc(KartYuku, MinGuc);
       .print(I, " inç için en az ", MinRam, " KiB RAM ve ", MinGuc, " W güç gerekli");
       .send(tedarik, achieve, parca_bul(R, I, MinRam, MinGuc)).
+!parca_iste(R, _)
    <- .print("Eski istek atlandı, rev ", R).
-!parca_iste(R, _)[error_msg(Hata)]
    <- .print("Tasarım yapılamadı: ", Hata);
       !cozumsuz(R, "parca_yok", 0).

/* Tedarik ajanından gelen sonuçlar; aynı mesaj yeniden gelebilsin diye belief silinir */

@cozum[atomic]
+cozum(R, P, M, S)[source(tedarik)]
    <- .abolish(cozum(_, _, _, _));
       !ilet(R, P, M, S).

+!ilet(R, P, M, S) : istek(R, I) & istenen(R, I)
    <- .send(gereksinim, tell, oneri(R, I, P, M, S)).
+!ilet(R, P, M, S) : istek(R, I)
    <- .send(gereksinim, tell, alternatif(R, I, P, M, S)).
+!ilet(R, _, _, _)
    <- .print("Eski çözüm yok sayıldı, rev ", R).

@cozum_yok[atomic]
+cozum_yok(R, Neden, D)[source(tedarik)]
    <- .abolish(cozum_yok(_, _, _));
       !cozumsuz(R, Neden, D).

// Kullanıcıya yalnızca kendi istediği ekranın neden olmadığı söylenir, ara denemeler söylenmez.
+!cozumsuz(R, Neden, D) : istek(R, I) & istenen(R, I)
    <- .send(gereksinim, tell, cozum_yok(R, Neden, D));
       !!yeniden_planla(R, I).
+!cozumsuz(R, _, _) : istek(R, I)
    <- !!yeniden_planla(R, I).
+!cozumsuz(R, _, _)
    <- .print("Eski çözüm yok sayıldı, rev ", R).

/* Yeniden planlama */

+!yeniden_planla(R, I) : rev(R)
    <- kucuk_ekran(I, Kucuk);
       !dene(R, Kucuk).
+!yeniden_planla(R, _)
    <- .print("Eski istek atlandı, rev ", R).
-!yeniden_planla(R, _)[error_msg(Hata)]
    <- .print("Yeniden planlanamadı: ", Hata).

+!dene(R, 0)
    <- .print("Uygun daha küçük ekran da bulunamadı, rev ", R).
+!dene(R, Kucuk)
    <- .print("Yeni plan: ", Kucuk, " inç denenecek");
       !parca_iste(R, Kucuk).

{ include("$jacamo/templates/common-cartago.asl") }
{ include("$jacamo/templates/common-moise.asl") }
