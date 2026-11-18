import java.awt.Color;

/** Görsel efekt parçacıklarının türleri ve üretici arayüzü. Simülasyon sonucuna dokunmaz. */
public final class Efekt {

    private Efekt() { }

    public enum Tur {
        BULUT,        // yumuşak duman/toz bulutu
        YILDIZ,       // dört köşeli kıvılcım
        ELMAS,        // buz/kaya kırığı
        HALKA,        // dairesel halka (portal, kabarcık)
        YER_HALKASI,  // yerde yayılan yassı halka (şok dalgası, su dalgası)
        IZ            // yerde kalan çizgi (palet izi, kızak izi)
    }

    /** Efekt üretmek isteyen sınıflara verilir. Koordinatlar hücre cinsinden (merkez = tam sayı). */
    @FunctionalInterface
    public interface Uretici {
        /**
         * @param boyut     başlangıç boyu (hücre oranı)
         * @param yukselme  saniyede yukarı hareket (hücre)
         * @param buyume    ömrü boyunca ne kadar büyüyeceği (1.0 = iki katı)
         * @param aci       dönüş açısı (radyan)
         */
        void ekle(Tur tur, double x, double y, Color renk, double boyut, double yukselme,
                  double buyume, int omurMs, double aci);
    }
}
