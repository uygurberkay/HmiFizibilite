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
    <- .concat("Pano rev ", R, " değerine ulaşmadı, istek bırakıldı.", Olay);
       !olay("hata", Olay).

+!ilk_tasarim(R) : rev(R) & ekran(I)
    <- -+istenen(R, I);
       !parca_iste(R, I).
+!ilk_tasarim(R)
    <- .concat("Eski istek atlandı, rev ", R, Olay);
       !olay("bilgi", Olay).

+!parca_iste(R, I) : rev(R)
    <- -+istek(R, I);
       ekran_bilgisi(I, Genislik, Yukseklik, KartYuku);
       hesapla_ram(Genislik, Yukseklik, MinRam);
       hesapla_guc(KartYuku, MinGuc);
       .concat(I, " inç için en az ", MinRam, " KiB RAM ve ", MinGuc, " W güç gerekli", Olay);
       !olay("bilgi", Olay);
       .send(tedarik, achieve, parca_bul(R, I, MinRam, MinGuc)).
+!parca_iste(R, _)
    <- .concat("Eski istek atlandı, rev ", R, Olay);
       !olay("bilgi", Olay).
-!parca_iste(R, _)[error_msg(Hata)]
    <- .concat("Tasarım yapılamadı: ", Hata, Olay);
       !olay("hata", Olay);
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
    <- .concat("Eski çözüm yok sayıldı, rev ", R, Olay);
       !olay("bilgi", Olay).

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
    <- .concat("Eski çözüm yok sayıldı, rev ", R, Olay);
       !olay("bilgi", Olay).

/* Yeniden planlama */

+!yeniden_planla(R, I) : rev(R)
    <- kucuk_ekran(I, Kucuk);
       !dene(R, Kucuk).
+!yeniden_planla(R, _)
    <- .concat("Eski istek atlandı, rev ", R, Olay);
       !olay("bilgi", Olay).
-!yeniden_planla(R, _)[error_msg(Hata)]
    <- .concat("Yeniden planlanamadı: ", Hata, Olay);
       !olay("hata", Olay).

+!dene(R, 0)
    <- .concat("Uygun daha küçük ekran da bulunamadı, rev ", R, Olay);
       !olay("hata", Olay);
       .send(gereksinim, tell, alternatif_yok(R)).
+!dene(R, Kucuk)
    <- .concat("Yeni plan: ", Kucuk, " inç denenecek", Olay);
       !olay("bilgi", Olay);
       !parca_iste(R, Kucuk).

// Olay hem terminale hem arayüze yazılır. Tur: "bilgi", "hata", "basari"
+!olay(Tur, Metin)
    <- .print(Metin);
       olay_yaz(Tur, Metin).

{ include("$jacamo/templates/common-cartago.asl") }
// Moise yükümlülüğü: gereksinimler toplanınca ilk tasarımı başlatır (src/org/fizibilite.xml)
+!sinirlari_belirle
    <- !olay("bilgi", "Yükümlülük: sınırları belirle");
       !tasarla(1).

{ include("$jacamo/templates/common-moise.asl") }
{ include("$jacamo/templates/org-obedient.asl") }
