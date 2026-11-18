import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;

/**
 * KENDİ EKLEDİĞİMİZ GÖVDE: Işınlanan.
 * Yeteneği "ışınlanabilir"dir. Metan gölünü geçemez ama gölün ardındaki ilk uygun
 * hücreye ışınlanır (Sabitler.GOL_ISINLANMA_MALIYET). Başka hiçbir sınıf değiştirilmedi:
 * zeminler yalnızca isinlanabilir() yeteneğine bakar.
 *
 * Efekt: kalkış noktasında portal halkası açılır, robot küçülüp şeffaflaşır, hayalet olarak gölün
 * üzerinden süzülür; varış noktasında portal açılır ve robot büyüyerek normal rengine döner.
 */
public class Isinlanan extends Govde {

    private static final Color RENK = new Color(0x8E5BD6);

    @Override public String ad() { return "ISINLANAN"; }
    @Override public String gorunenAd() { return "Işınlanan"; }
    @Override public String yetenekMetni() { return "ışınlanabilir"; }
    @Override public Color renk() { return RENK; }
    @Override public boolean isinlanabilir() { return true; }

    private static boolean isinlanma(Adim adim) {
        return adim.mesafe() > 1.5;
    }

    @Override
    public void arkaAksesuarCiz(Graphics2D g, double cx, double cy, double r, double faz) {
        g.setColor(new Color(0xD9C3F7));
        g.setStroke(new BasicStroke((float) (r * 0.12), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                1f, new float[]{(float) (r * 0.35), (float) (r * 0.3)}, (float) (faz * r * 0.2)));
        g.draw(new Ellipse2D.Double(cx - r * 1.3, cy - r * 1.3, r * 2.6, r * 2.6));
    }

    @Override
    public void onAksesuarCiz(Graphics2D g, double cx, double cy, double r, double faz) {
        g.setColor(new Color(0xFFE066));
        yildiz(g, cx + r * 1.0, cy - r * 1.0, r * (0.34 + 0.06 * Math.sin(faz * 2)));
        yildiz(g, cx - r * 1.05, cy + r * 0.65, r * (0.24 + 0.05 * Math.cos(faz * 2)));
    }

    private static void yildiz(Graphics2D g, double x, double y, double s) {
        Path2D p = new Path2D.Double();
        p.moveTo(x, y - s);
        p.quadTo(x, y, x + s, y);
        p.quadTo(x, y, x, y + s);
        p.quadTo(x, y, x - s, y);
        p.quadTo(x, y, x, y - s);
        g.fill(p);
    }

    @Override
    public double konumIlerlemesi(Adim adim, double t) {
        if (!isinlanma(adim)) {
            return t;
        }
        // kalkışta yerinde solar, hayalet olarak süzülür, varışta yerinde belirir
        if (t < 0.22) return 0;
        if (t > 0.78) return 1;
        return (t - 0.22) / 0.56;
    }

    @Override
    public Poz hareketPozu(AdimBaglami b) {
        double t = b.t();
        if (!isinlanma(b.adim())) {
            return Poz.DUZ;
        }
        if (t < 0.22) {                         // solma
            double f = t / 0.22;
            return new Poz(0, 0, 1 - 0.78 * f, 1 - 0.45 * f, 1 - 0.45 * f, 2.0 * f);
        }
        if (t > 0.78) {                         // belirme
            double f = (t - 0.78) / 0.22;
            double pop = 1 + 0.12 * Math.sin(Math.PI * f);
            return new Poz(0, 0, 0.22 + 0.78 * f, (0.55 + 0.45 * f) * pop, (0.55 + 0.45 * f) * pop,
                    -2.0 * (1 - f));
        }
        // hayalet süzülmesi
        return new Poz(0, -0.05 * Math.sin((t - 0.22) / 0.56 * Math.PI), 0.22 + 0.06 * Math.sin(t * 30),
                0.55, 0.55, 0);
    }

    @Override
    public void adimBasladi(AdimBaglami b, Efekt.Uretici u) {
        if (isinlanma(b.adim())) {
            portal(u, b.adim().sx(), b.adim().sy());
        }
    }

    @Override
    public void adimSurerken(AdimBaglami b, Efekt.Uretici u) {
        if (isinlanma(b.adim()) && b.t() > 0.2 && b.t() < 0.8) {
            u.ekle(Efekt.Tur.YILDIZ, b.x() + rastgele(0.2), b.y() + rastgele(0.25),
                    new Color(0xFFE066), 0.07, 0.2, 0.3, 650, Math.random() * 3);
            u.ekle(Efekt.Tur.YILDIZ, b.x() + rastgele(0.2), b.y() + rastgele(0.25),
                    new Color(0xD9C3F7), 0.05, 0.1, 0.3, 550, Math.random() * 3);
        }
    }

    @Override
    public void adimBitti(AdimBaglami b, Efekt.Uretici u) {
        if (isinlanma(b.adim())) {
            portal(u, b.adim().tx(), b.adim().ty());
        }
    }

    /** Portal: iç içe halkalar ve etrafa saçılan yıldızlar. */
    private static void portal(Efekt.Uretici u, double x, double y) {
        u.ekle(Efekt.Tur.HALKA, x, y, new Color(0xB28DFF), 0.30, 0, 1.1, 800, 0);
        u.ekle(Efekt.Tur.HALKA, x, y, new Color(0xFFFFFF), 0.18, 0, 1.5, 650, 0);
        u.ekle(Efekt.Tur.HALKA, x, y, new Color(0x8E5BD6), 0.40, 0, 0.7, 950, 0);
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4 + Math.random() * 0.4;
            u.ekle(Efekt.Tur.YILDIZ, x + Math.cos(a) * 0.22, y + Math.sin(a) * 0.22,
                    i % 2 == 0 ? new Color(0xFFE066) : new Color(0xD9C3F7), 0.08, Math.sin(a) * -0.4 + 0.2,
                    0.5, 800, Math.random() * 3);
        }
    }
}
