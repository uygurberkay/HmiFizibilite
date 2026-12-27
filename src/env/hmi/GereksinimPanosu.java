package hmi;

import cartago.*;

/** Onaylı gereksinimleri tutar. Panoyu izleyen ajanlar değerleri belief olarak görür. */
public class GereksinimPanosu extends Artifact {

    void init() {
        defineObsProperty("rev", 0);
    }

    /** Örnek: yaz("ekran", 4.3) ajanlarda ekran(4.3) belief'ini oluşturur veya günceller. */
    @OPERATION
    void yaz(String alan, Object deger) {
        if (hasObsProperty(alan)) {
            getObsProperty(alan).updateValue(deger);
        } else {
            defineObsProperty(alan, deger);
        }
    }

    /** Değişiklikler bitince çağrılır; yeni rev tasarımı yeniden başlatır. */
    @OPERATION
    void yayinla() {
        ObsProperty rev = getObsProperty("rev");
        rev.updateValue(rev.intValue() + 1);
    }
}
