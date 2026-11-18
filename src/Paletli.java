import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

/** Paletli gövde: özel yeteneği yoktur. Giderken titrer, yerde palet izi bırakır, zorlu zeminde moloz kopartır. */
public class Paletli extends Govde {

    private static final Color RENK = new Color(0xB86AD1);

    @Override public String ad() { return "PALETLI"; }
    @Override public String gorunenAd() { return "Paletli"; }
    @Override public String yetenekMetni() { return "özel yeteneği yok"; }
    @Override public Color renk() { return RENK; }

    @Override
    public void arkaAksesuarCiz(Graphics2D g, double cx, double cy, double r, double faz) {
        double w = r * 2.15, h = r * 0.62;
        double x = cx - w / 2, y = cy + r * 0.62;
        g.setColor(new Color(0x6E3C80));
        g.fill(new RoundRectangle2D.Double(x, y, w, h, h, h));
        // palet dişlileri: hareket ederken yuvarlanır
        double aralik = (w - h * 1.1) / 3.0;
        double dongu = 4 * aralik;
        g.setColor(new Color(0xE9C9F2));
        for (int i = 0; i < 4; i++) {
            double px = x + h * 0.55 + (i * aralik + faz * h * 0.12) % dongu;
            if (px < x + w - h * 0.4) {
                g.fill(new Ellipse2D.Double(px - h * 0.14, y + h / 2 - h * 0.14, h * 0.28, h * 0.28));
            }
        }
    }

    @Override
    public Poz hareketPozu(AdimBaglami b) {
        double t = b.t();
        return new Poz(0.012 * Math.sin(t * 70.0), 0.010 * Math.sin(t * 53.0 + 1.0), 1, 1, 1, 0);
    }

    @Override
    public void adimSurerken(AdimBaglami b, Efekt.Uretici u) {
        Yon y = b.yon();
        double aci = Math.atan2(y.dy(), y.dx());
        double yan = 0.17;
        // iki palet izi
        for (int i = -1; i <= 1; i += 2) {
            u.ekle(Efekt.Tur.IZ, b.x() - y.dx() * 0.1 + (-y.dy()) * yan * i,
                    b.y() + 0.22 - y.dy() * 0.1 + y.dx() * yan * i,
                    new Color(0x8D5B9E), 0.22, 0, 0, 1600, aci);
        }
        if (b.altinda().zorlu()) {
            u.ekle(Efekt.Tur.BULUT, b.x() - y.dx() * 0.3 + rastgele(0.1), b.y() + 0.25,
                    new Color(0xC7A9C9), 0.09, 0.2, 1.4, 750, 0);
        }
    }
}
