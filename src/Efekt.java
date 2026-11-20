import java.awt.Color;

/**
 * Görsel efekt parçacıklarının türleri ve üretici arayüzü. Simülasyon sonucuna
 * dokunmaz.
 */
public final class Efekt {

    private Efekt() {
    }

    public enum Tur {
        BULUT,
        YILDIZ,
        ELMAS,
        HALKA,
        YER_HALKASI,
        IZ
    }

    @FunctionalInterface
    public interface Uretici {
        void ekle(Tur tur, double x, double y, Color renk, double boyut, double yukselme,
                double buyume, int omurMs, double aci);
    }
}
