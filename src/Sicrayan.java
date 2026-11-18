import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;

/** Sıçrayan gövde: kayaların üzerinden atlayabilir. Her hücrede zıplar, inince şok dalgası yayar. */
public class Sicrayan extends Govde {

    private static final Color RENK = new Color(0xFF8A7A);

    @Override public String ad() { return "SICRAYAN"; }
    @Override public String gorunenAd() { return "Sıçrayan"; }
    @Override public String yetenekMetni() { return "atlayabilir"; }
    @Override public Color renk() { return RENK; }
    @Override public boolean atlayabilir() { return true; }

    @Override
    public void arkaAksesuarCiz(Graphics2D g, double cx, double cy, double r, double faz) {
        Path2D yay = new Path2D.Double();
        double ust = cy + r * 0.75, alt = cy + r * 1.35;
        int halka = 4;
        yay.moveTo(cx, ust);
        for (int i = 0; i < halka; i++) {
            double y1 = ust + (alt - ust) * (i + 0.5) / halka;
            double y2 = ust + (alt - ust) * (i + 1) / halka;
            yay.lineTo(cx + (i % 2 == 0 ? r * 0.5 : -r * 0.5), y1);
            yay.lineTo(cx, y2);
        }
        g.setStroke(new BasicStroke((float) (r * 0.16), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(0xB0453A));
        g.draw(yay);
    }

    @Override
    public Poz hareketPozu(AdimBaglami b) {
        double t = b.t();
        double s = Math.sin(Math.PI * t);
        boolean yuksek = b.altinda().zorlu() || b.adim().mesafe() > 1.5;
        double yukseklik = yuksek ? 0.40 : 0.20;
        // inişe yakın yassılma, havadayken uzama
        double ini = t > 0.82 ? Math.sin(Math.PI * (t - 0.82) / 0.18) : 0;
        double sx = 1 - 0.08 * s + 0.16 * ini;
        double sy = 1 + 0.14 * s - 0.18 * ini;
        return new Poz(0, -yukseklik * s, 1, sx, sy, 0);
    }

    @Override
    public void adimBasladi(AdimBaglami b, Efekt.Uretici u) {
        u.ekle(Efekt.Tur.BULUT, b.x(), b.y() + 0.28, new Color(0xEBCFC0), 0.08, 0.1, 1.3, 500, 0);
    }

    @Override
    public void adimBitti(AdimBaglami b, Efekt.Uretici u) {
        double x = b.adim().tx(), y = b.adim().ty() + 0.3;
        u.ekle(Efekt.Tur.YER_HALKASI, x, y, new Color(0xFFFFFF), 0.18, 0, 1.8, 520, 0);
        u.ekle(Efekt.Tur.YER_HALKASI, x, y, new Color(0xFFB3A7), 0.10, 0, 2.4, 650, 0);
        u.ekle(Efekt.Tur.BULUT, x - 0.25, y, new Color(0xEBCFC0), 0.08, 0.1, 1.5, 600, 0);
        u.ekle(Efekt.Tur.BULUT, x + 0.25, y, new Color(0xEBCFC0), 0.08, 0.1, 1.5, 600, 0);
    }
}
