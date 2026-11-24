import java.awt.Color;
import java.awt.Graphics2D;

public abstract class Govde {

    public abstract String ad();

    public abstract String gorunenAd();

    public abstract String yetenekMetni();

    public abstract Color renk();

    public boolean ucabilir() {
        return false;
    }

    public boolean atlayabilir() {
        return false;
    }

    public boolean kayabilir() {
        return false;
    }

    public boolean isinlanabilir() {
        return false;
    }

    public record Poz(double dx, double dy, double alfa, double olcekX, double olcekY, double aci) {
        public static final Poz DUZ = new Poz(0, 0, 1, 1, 1, 0);
    }

    public double konumIlerlemesi(Adim adim, double t) {
        return t;
    }

    public Poz hareketPozu(AdimBaglami b) {         //arayüz
        return Poz.DUZ;
    }

    public void adimBasladi(AdimBaglami b, Efekt.Uretici u) {
    }

    public void adimSurerken(AdimBaglami b, Efekt.Uretici u) {
    }

    public void adimBitti(AdimBaglami b, Efekt.Uretici u) {
    }

    public void arkaAksesuarCiz(Graphics2D g, double cx, double cy, double r, double faz) {
    }

    public void onAksesuarCiz(Graphics2D g, double cx, double cy, double r, double faz) {
    }

    protected static double rastgele(double aralik) {
        return (Math.random() - 0.5) * 2 * aralik;
    }
}
