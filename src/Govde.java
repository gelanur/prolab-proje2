import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Robot gövdesinin soyut üst sınıfı.
 *
 * Gövde, zeminlere "ne olduğunu" değil "ne yapabildiğini" söyler (yetenek metotları).
 * Zemin sınıfları yalnızca bu yeteneklere bakar; hiçbir yerde gövdenin sınıf adı sorulmaz.
 * Yeni gövde eklemek = bu sınıftan türetmek + GovdeKaydi'na tek satır eklemek.
 */
public abstract class Govde {

    /** Dosyalardaki ad (ör. PALETLI) */
    public abstract String ad();

    /** Arayüzde görünen ad (ör. Paletli) */
    public abstract String gorunenAd();

    /** Arayüzdeki kısa yetenek açıklaması */
    public abstract String yetenekMetni();

    /** Robotun ana rengi */
    public abstract Color renk();

    // ---- Yetenekler: varsayılan hiçbiri yok ----
    public boolean ucabilir() { return false; }
    public boolean atlayabilir() { return false; }
    public boolean kayabilir() { return false; }
    public boolean isinlanabilir() { return false; }

    // ---- Çizim kancaları: her gövde kendi aksesuarını çizer (polimorfizm) ----
    /** Gövdenin ARKASINA çizilen parçalar (palet, yay, kızak...) */
    public void arkaAksesuarCiz(Graphics2D g, double cx, double cy, double r) { }

    /** Gövdenin ÖNÜNE çizilen parçalar (pervane, ışıltı...) */
    public void onAksesuarCiz(Graphics2D g, double cx, double cy, double r) { }
}
