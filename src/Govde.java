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

    // ---- Hareket efektleri: her gövde kendi efektini tanımlar (polimorfizm) ----

    /** Hareket sırasında robotun çizim kayması, saydamlığı, ölçeği ve dönüşü. dx, dy hücre cinsinden. */
    public record Poz(double dx, double dy, double alfa, double olcekX, double olcekY, double aci) {
        public static final Poz DUZ = new Poz(0, 0, 1, 1, 1, 0);
    }

    /** Adım boyunca konumun ilerlemesi (0..1 girer, 0..1 çıkar). Varsayılan: doğrusal. */
    public double konumIlerlemesi(Adim adim, double t) { return t; }

    /** Hareket sırasındaki poz (zıplama, süzülme, şeffaflaşma...). */
    public Poz hareketPozu(AdimBaglami b) { return Poz.DUZ; }

    /** Adım başlarken tek seferlik efekt. */
    public void adimBasladi(AdimBaglami b, Efekt.Uretici u) { }

    /** Adım sürerken yaklaşık her 50 ms'de bir çağrılır. */
    public void adimSurerken(AdimBaglami b, Efekt.Uretici u) { }

    /** Adım biterken tek seferlik efekt. */
    public void adimBitti(AdimBaglami b, Efekt.Uretici u) { }

    // ---- Çizim kancaları: her gövde kendi aksesuarını çizer ----
    /** Gövdenin ARKASINA çizilen parçalar (palet, yay, kızak...). faz: hareket sırasında artan dönüş fazı. */
    public void arkaAksesuarCiz(Graphics2D g, double cx, double cy, double r, double faz) { }

    /** Gövdenin ÖNÜNE çizilen parçalar (pervane, ışıltı...) */
    public void onAksesuarCiz(Graphics2D g, double cx, double cy, double r, double faz) { }

    // ---- Yardımcılar ----
    protected static double rastgele(double aralik) {
        return (Math.random() - 0.5) * 2 * aralik;
    }
}
