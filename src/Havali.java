import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;

/** Havalı gövde: uçabilir. Pervanesi döner, zorlu zeminin üstünde altında bulut gibi duman bırakır. */
public class Havali extends Govde {

    private static final Color RENK = new Color(0xFF9EBB);

    @Override public String ad() { return "HAVALI"; }
    @Override public String gorunenAd() { return "Havalı"; }
    @Override public String yetenekMetni() { return "uçabilir"; }
    @Override public Color renk() { return RENK; }
    @Override public boolean ucabilir() { return true; }

    @Override
    public void onAksesuarCiz(Graphics2D g, double cx, double cy, double r, double faz) {
        double top = cy - r * 1.02;
        g.setStroke(new BasicStroke((float) (r * 0.14), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(0x9C3F63));
        g.draw(new Line2D.Double(cx, cy - r * 0.8, cx, top - r * 0.12));
        // pervane: faz ile "dönüyormuş" gibi enine daralıp genişler
        double genislikOrani = Math.abs(Math.cos(faz * 1.3));
        double yarim = r * (0.25 + 0.75 * genislikOrani);
        AffineTransform eski = g.getTransform();
        g.translate(cx, top - r * 0.12);
        g.setColor(new Color(0xFFD1E0));
        g.fill(new Ellipse2D.Double(-yarim, -r * 0.1, yarim * 2, r * 0.2));
        g.setTransform(eski);
        g.setColor(new Color(0x9C3F63));
        g.fill(new Ellipse2D.Double(cx - r * 0.1, top - r * 0.22, r * 0.2, r * 0.2));
    }

    @Override
    public Poz hareketPozu(AdimBaglami b) {
        double t = b.t();
        if (b.adim().tur() == Adim.Tur.SAVRULDU) {
            // toz fırtınası savurur: döne döne yerinde kalır
            return new Poz(0.06 * Math.sin(t * 8 * Math.PI), -0.10 - 0.05 * Math.sin(Math.PI * t),
                    1, 1, 1, 3.0 * Math.PI * t);
        }
        return new Poz(0, -0.10 + 0.014 * Math.sin(t * 4 * Math.PI), 1, 1, 1, 0.05 * Math.sin(t * 2 * Math.PI));
    }

    @Override
    public void adimSurerken(AdimBaglami b, Efekt.Uretici u) {
        if (b.altinda().zorlu()) {
            // altında üst üste binen bulut gibi duman
            u.ekle(Efekt.Tur.BULUT, b.x() + rastgele(0.12), b.y() + 0.22, new Color(0xE3D3DD),
                    0.15, 0.45, 1.6, 1000, 0);
            u.ekle(Efekt.Tur.BULUT, b.x() + rastgele(0.2), b.y() + 0.28, new Color(0xF4EAF0),
                    0.10, 0.3, 1.4, 800, 0);
        }
    }
}
