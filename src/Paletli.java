import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

/** Paletli gövde: özel yeteneği yoktur. */
public class Paletli extends Govde {

    private static final Color RENK = new Color(0xB86AD1);

    @Override public String ad() { return "PALETLI"; }
    @Override public String gorunenAd() { return "Paletli"; }
    @Override public String yetenekMetni() { return "özel yeteneği yok"; }
    @Override public Color renk() { return RENK; }

    @Override
    public void arkaAksesuarCiz(Graphics2D g, double cx, double cy, double r) {
        double w = r * 2.15, h = r * 0.62;
        double x = cx - w / 2, y = cy + r * 0.62;
        g.setColor(new Color(0x6E3C80));
        g.fill(new RoundRectangle2D.Double(x, y, w, h, h, h));
        g.setColor(new Color(0xE9C9F2));
        for (int i = 0; i < 4; i++) {
            double px = x + h * 0.55 + i * (w - h * 1.1) / 3.0;
            g.fill(new Ellipse2D.Double(px - h * 0.14, y + h / 2 - h * 0.14, h * 0.28, h * 0.28));
        }
    }
}
