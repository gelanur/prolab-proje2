import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;

/** Sıçrayan gövde: kayaların üzerinden atlayabilir. */
public class Sicrayan extends Govde {

    private static final Color RENK = new Color(0xFF8A7A);

    @Override public String ad() { return "SICRAYAN"; }
    @Override public String gorunenAd() { return "Sıçrayan"; }
    @Override public String yetenekMetni() { return "atlayabilir"; }
    @Override public Color renk() { return RENK; }
    @Override public boolean atlayabilir() { return true; }

    @Override
    public void arkaAksesuarCiz(Graphics2D g, double cx, double cy, double r) {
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
}
