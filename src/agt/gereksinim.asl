// Eksik bilgiyi sorar, onay alır, raporu yazdırır.
//
// taslak(Alan, Deger, Kaynak): henüz panoya yazılmamış bilgi. Kaynak: kullanici veya oneri.
// onceki(A): parça tablosu değişti; A, yeniden kontrolden önceki aşama. Sonuç aynı çıkarsa A'ya dönülür.
// asama(A): bilgi -> kosul_onayi -> tasarim -> oneri_onayi -> tamamlandi (çözüm çıkmazsa cozum_yok)

/* Bilgiler ve kurallar */

asama(bilgi).

zorunlu("kullanim", "Panel nerede kullanılacak: fabrikada mı, ev cihazında mı?").
zorunlu("ekran", "Ekran kaç inç olsun?").
zorunlu("butce", "Parçalar için en fazla kaç dolar harcayabilirsiniz?").

// Kullanım alanına göre önerilen koşullar; kullanıcı onaylamadan panoya yazılmaz.
onerilen("endustriyel", "besleme", 24).
onerilen("endustriyel", "haberlesme", "RS-485").
onerilen("endustriyel", "sure", 30).
onerilen("ev", "besleme", 5).
onerilen("ev", "haberlesme", "Wi-Fi").
onerilen("ev", "sure", 30).

kullanim_adi("endustriyel", "endüstriyel").
kullanim_adi("ev", "ev cihazı").

eksik_sorular(L) :- .findall(S, zorunlu(A, S) & not taslak(A, _, _), L).

birlesik([X], _, X).
birlesik([X | Kalan], Ayrac, T) :- Kalan \== [] & birlesik(Kalan, Ayrac, T2) & .concat(X, Ayrac, T2, T).

// Kullanıcı koşulları yeniden onaylarken gelen sonuç da eski sayılır.
gecerli(R) :- rev(R) & not asama(bilgi) & not asama(kosul_onayi).

neden_metni("butce_asimi", D, T) :- butce(B) &
    .concat("Bu istek için en ucuz çözüm ", D, " USD tutuyor ve ", B, " USD bütçenizi aşıyor.", T).
neden_metni("sure_asimi", D, T) :- sure(G) &
    .concat("Parçalar en erken ", D, " günde geliyor, sınırınız ", G, " gün.", T).
neden_metni(_, _, "Katalogda bu koşullara uyan parça yok.").

/* Başlangıç: pano en son izlendiği için rev(0) geldiğinde terminal de hazırdır */

+rev(0)
    <- .print("hazır");
       dinle;
       arayuzu_ac;
       !soyle("Merhaba, nasıl bir kontrol paneli istiyorsunuz? Örnek: Fabrika için 4,3 inç ekran, bütçem 50 dolar.").

/* Kullanıcı mesajları: atomic, art arda gelen mesajlar birbirine karışmasın */

@mesaj[atomic]
+mesaj(M)
    <- sohbet_yaz("kullanici", M);
       !anla(M, Niyet, Alanlar);
       !isle(Niyet, Alanlar).

/* Gemini hata verirse ajan yedek yola geçer: kurallı çözümleyici, hazır soru metni, gerekçesiz rapor */

+!anla(M, Niyet, Alanlar)
    <- anla(M, Niyet, Alanlar).
-!anla(M, Niyet, Alanlar)
    <- !olay("hata", "Gemini cevap vermedi, kurallı çözümleyiciye geçildi");
       anla_kuralli(M, Niyet, Alanlar).

+!soru_metni(Sorular, Metin)
    <- soru_yaz(Sorular, Metin).
-!soru_metni(Sorular, Metin) : birlesik(Sorular, " ", Metin)
    <- !olay("hata", "Gemini soruyu yazamadı, hazır metin kullanıldı").

+!isle(_, Alanlar) : Alanlar \== []
    <- for (.member([A, D], Alanlar)) { !guncelle(A, D) };
       !degerlendir.
+!isle("onay", _) : asama(kosul_onayi)
    <- !gereksinimleri_yayinla.
+!isle("onay", _) : asama(oneri_onayi)
    <- !tasarimi_onayla.
+!isle("ret", _) : asama(kosul_onayi)
    <- !soyle("Hangi koşulu değiştirelim? Örnek: CAN olsun, 20 gün.").
+!isle("ret", _) : asama(oneri_onayi)
    <- !soyle("Tasarım onaylanmadı. Neyi değiştirelim? Örnek: 7 inç olsun, bütçem 60 dolar.").
+!isle(_, _) : asama(bilgi) & eksik_sorular(L)
    <- !soyle("Bunu anlayamadım.");
       !sor(L).
+!isle(_, _) : asama(tasarim)
    <- !soyle("Tasarım henüz hazırlanıyor.").
+!isle(_, _) : asama(tamamlandi)
    <- !soyle("Tasarım onaylandı. Değişiklik için yeni değeri yazabilirsiniz, örneğin 5 inç.").
+!isle(_, _) : asama(cozum_yok)
    <- !soyle("Devam etmek için bir koşulu değiştirin, örneğin bütçem 60 dolar.").
+!isle(_, _)
    <- !soyle("Bunu anlayamadım. Onaylıyorsanız evet yazın veya değişikliği belirtin.").

// Aynı değer yeniden söylendi: değişiklik yok, yalnızca artık kullanıcının tercihi.
+!guncelle(A, D) : taslak(A, D, _)
    <- .abolish(taslak(A, _, _));
       +taslak(A, D, kullanici).
// Kullanım alanı değişince eski öneriler geçersizdir, koşullar yeniden onaylanır.
+!guncelle("kullanim", D)
    <- .abolish(taslak("kullanim", _, _));
       .abolish(taslak(_, _, oneri));
       .abolish(kosullar_onayli);
       +taslak("kullanim", D, kullanici);
       +degisti.
+!guncelle(A, D)
    <- .abolish(taslak(A, _, _));
       +taslak(A, D, kullanici);
       +degisti.

+!degerlendir : eksik_sorular(L) & L \== []
    <- !sor(L).
+!degerlendir : not kosullar_onayli
    <- !onerileri_ekle;
       !kosullari_sor.
+!degerlendir : degisti
    <- !gereksinimleri_yayinla.
+!degerlendir
    <- !soyle("Bu değerler zaten geçerli.").

+!sor(Sorular)
    <- !soru_metni(Sorular, Metin);
       !olay("bilgi", "Eksik bilgi soruldu");
       !soyle(Metin).

+!onerileri_ekle : taslak("kullanim", K, _)
    <- for (onerilen(K, A, D) & not taslak(A, _, _)) { +taslak(A, D, oneri) }.

+!kosullari_sor
    :  taslak("kullanim", K, _) & kullanim_adi(K, Ad) & taslak("ekran", E, _) & taslak("butce", B, _) &
       taslak("besleme", V, _) & taslak("haberlesme", H, _) & taslak("sure", G, _)
    <- !asamaya_gec(kosul_onayi);
       .concat("Kullanım: ", Ad, ", ekran: ", E, " inç, bütçe: ", B, " USD.\nKoşullar: ", V,
               " V besleme, ", H, " bağlantısı, en fazla ", G, " gün teslim süresi. Uygun mu?", M);
       !olay("bilgi", "Koşullar onaya sunuldu");
       !soyle(M).

/* Panoya yazma: yeni rev, tasarım ajanını başlatır */

+!gereksinimleri_yayinla
    <- .abolish(degisti);
       +kosullar_onayli;
       .abolish(bekleyen(_, _, _, _));
       .abolish(son_neden(_));
       .abolish(onceki(_));
       .abolish(tablo_duyurulacak);
       !asamaya_gec(tasarim);
       for (taslak(A, D, _) & A \== "kullanim") { yaz(A, D) };
       !soyle("Gereksinimler kaydedildi, tasarım hazırlanıyor.");
       yayinla.

+rev(N) : N > 0
    <- ?ekran(I);
       ?butce(B);
       ?sure(G);
       kosullar_yaz(N, B, G);
       .concat("Tasarım istendi: ", I, " inç, ", B, " USD, ", G, " gün, Rev ", N, Olay);
       !olay("bilgi", Olay);
       !tasarim_iste(N).

// İlk tasarımı mesaj değil, Moise yükümlülüğü (sinirlari_belirle) başlatır.
+!tasarim_iste(1).
+!tasarim_iste(N)
    <- .send(tasarim, achieve, tasarla(N)).

/* Parça tablosu değişti: eldeki tasarım yeni rev ile baştan kontrol edilir */

@tablo[atomic]
+tablo_degisti(N)[source(tedarik)]
    <- .abolish(tablo_degisti(_));
       !yeniden_kontrol.

+!yeniden_kontrol : asama(bilgi) | asama(kosul_onayi). // tasarım henüz istenmedi
+!yeniden_kontrol : asama(tasarim)
    <- yayinla.
+!yeniden_kontrol : asama(A)
    <- .abolish(onceki(_));
       +onceki(A);
       +tablo_duyurulacak;
       !asamaya_gec(tasarim);
       yayinla.

+!degismedi
    <- .abolish(onceki(_));
       .abolish(tablo_duyurulacak);
       !olay("bilgi", "Tablo değişikliği sonucu etkilemedi").

+!duyur(T) : tablo_duyurulacak
    <- .abolish(tablo_duyurulacak);
       .concat("Parça tablosu değişti. ", T, T2);
       !soyle(T2).
+!duyur(T)
    <- !soyle(T).

/* Tasarım ajanından gelen sonuçlar: eski rev'e ait olanlar yok sayılır */

@oneri[atomic]
+oneri(R, I, P, M, S)[source(tasarim)]
    <- .abolish(oneri(_, _, _, _, _));
       !sonuc(R, "Tasarım hazır", I, P, M, S).

@alternatif[atomic]
+alternatif(R, I, P, M, S)[source(tasarim)]
    <- .abolish(alternatif(_, _, _, _, _));
       !sonuc(R, "Alternatif öneri", I, P, M, S).

+!sonuc(R, _, I, P, M, S) : gecerli(R) & onceki(A) & A \== cozum_yok & bekleyen(I, P, M, S)
    <- !asamaya_gec(A);
       !degismedi.
+!sonuc(R, Baslik, I, P, M, S) : gecerli(R)
    <- .abolish(onceki(_));
       -+bekleyen(I, P, M, S);
       !asamaya_gec(oneri_onayi);
       .concat(Baslik, ": ", I, " inç ekran, ", M, " USD, ", S, " gün. Onaylıyor musunuz?", T);
       !duyur(T).
+!sonuc(R, _, _, _, _, _)
    <- .concat("Eski sonuç yok sayıldı, rev ", R, Olay);
       !olay("bilgi", Olay).

@cozum_yok[atomic]
+cozum_yok(R, Neden, D)[source(tasarim)]
    <- .abolish(cozum_yok(_, _, _));
       !cozumsuz(R, Neden, D).

+!cozumsuz(R, Neden, D) : gecerli(R) & neden_metni(Neden, D, T) & onceki(_) & son_neden(T)
    <- !asamaya_gec(cozum_yok). // aynı neden yinelenmez
+!cozumsuz(R, Neden, D) : gecerli(R) & neden_metni(Neden, D, T)
    <- -+son_neden(T);
       !asamaya_gec(cozum_yok);
       !duyur(T).
+!cozumsuz(R, _, _)
    <- .concat("Eski sonuç yok sayıldı, rev ", R, Olay);
       !olay("bilgi", Olay).

@alternatif_yok[atomic]
+alternatif_yok(R)[source(tasarim)]
    <- .abolish(alternatif_yok(_));
       !alternatifsiz(R).

+!alternatifsiz(R) : gecerli(R) & onceki(cozum_yok) & tablo_duyurulacak
    <- !degismedi.
+!alternatifsiz(R) : gecerli(R)
    <- .abolish(onceki(_));
       !duyur("Daha küçük ekranlar da uymuyor. Bir koşulu değiştirin, örneğin bütçem 60 dolar.").
+!alternatifsiz(_).

/* Onay ve rapor: sayılar yalnızca ajanın bildiklerinden gelir */

+!tasarimi_onayla
    :  bekleyen(I, P, M, S) & butce(B) & sure(G) & besleme(V) & haberlesme(H) &
       birlesik(P, ", ", Parcalar)
    <- .abolish(taslak("ekran", _, _));
       +taslak("ekran", I, kullanici);
       yaz("ekran", I);
       .concat("Ekran         ", I, " inç\n",
               "Besleme       ", V, " V\n",
               "Haberleşme    ", H, "\n",
               "Parçalar      ", Parcalar, "\n",
               "Maliyet       ", M, " / ", B, " USD\n",
               "Teslim        ", S, " / ", G, " gün", Rapor);
       .concat("Tasarım onaylandı.\n", Rapor, T);
       goster(T);
       rapor_yaz(Rapor);
       sohbet_yaz("asistan", "Tasarım onaylandı. Rapor aşağıda.");
       .concat(I, " inç tasarım onaylandı", Olay);
       !olay("basari", Olay);
       !asamaya_gec(tamamlandi);
       ?rev(R);
       !!gerekce_ekle(R, Rapor).

// Rapor beklemeden gösterilir, gerekçe gelince eklenir. Bu arada koşullar değiştiyse gerekçe atılır.
+!gerekce_ekle(R, Rapor)
    <- !veriler(Rapor, Veriler);
       gerekce_yaz(Veriler, Gerekce);
       !gerekceyi_goster(R, Rapor, Gerekce).
-!gerekce_ekle(_, _)
    <- !olay("hata", "Gemini gerekçe yazamadı, rapor yalnızca sayılarla gösteriliyor").

+!veriler(Rapor, Veriler) : son_neden(N)
    <- .concat(Rapor, "\nNot: İlk istenen ekran uymadı. ", N, Veriler).
+!veriler(Rapor, Rapor).

+!gerekceyi_goster(_, _, "").
@gerekce[atomic]
+!gerekceyi_goster(R, Rapor, Gerekce) : rev(R) & asama(tamamlandi)
    <- .concat("Gerekçe: ", Gerekce, T);
       goster(T);
       .concat(Rapor, "\n\n", T, Tam);
       rapor_yaz(Tam).
+!gerekceyi_goster(_, _, _).

/* Terminal ve arayüz birlikte güncellenir */

+!soyle(Metin)
    <- goster(Metin);
       sohbet_yaz("asistan", Metin).

+!asamaya_gec(A)
    <- -+asama(A);
       .term2string(A, Ad);
       asama_yaz(Ad).

// Olay hem terminale hem arayüze yazılır. Tur: "bilgi", "hata", "basari"
+!olay(Tur, Metin)
    <- .print(Metin);
       olay_yaz(Tur, Metin).

{ include("$jacamo/templates/common-cartago.asl") }
/*
 * Moise yükümlülükleri (src/org/fizibilite.xml): ilk tasarımın adımları. Hedefin planı bitince yükümlülük
 * yerine gelmiş sayılır. Sonraki rev'ler ve yeniden planlama mesajlarla yürür.
 */

+!gereksinim_topla
    <- !olay("bilgi", "Yükümlülük: gereksinimleri topla");
       .wait(rev(N) & N > 0).

+!onay_al
    <- !olay("bilgi", "Yükümlülük: tasarım için onay al");
       .wait(asama(tamamlandi)).

+!rapor_ver
    <- .wait(asama(tamamlandi));
       !olay("basari", "Yükümlülük tamam: rapor verildi").

{ include("$jacamo/templates/common-moise.asl") }
{ include("$jacamo/templates/org-obedient.asl") }
