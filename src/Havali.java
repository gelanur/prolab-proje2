import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;

/** Havalı gövde: uçabilir; metan gölünün üzerinden geçer, toz fırtınası onu savurur. */
public class Havali extends Govde {

    private static final Color RENK = new Color(0xFF9EBB);

    @Override public String ad() { return "HAVALI"; }
    @Override public String gorunenAd() { return "Havalı"; }
    @Override public String yetenekMetni() { return "uçabilir"; }
    @Override public Color renk() { return RENK; }
    @Override public boolean ucabilir() { return true; }

    @Override
    public void onAksesuarCiz(Graphics2D g, double cx, double cy, double r) {
        double top = cy - r * 1.02;
        g.setStroke(new BasicStroke((float) (r * 0.14), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(0x9C3F63));
        g.draw(new Line2D.Double(cx, cy - r * 0.8, cx, top - r * 0.12));
        AffineTransform eski = g.getTransform();
        g.setColor(new Color(0xFFD1E0));
        for (int i = 0; i < 2; i++) {
            g.translate(cx, top - r * 0.12);
            g.rotate(i == 0 ? -0.12 : 0.12);
            double yon = i == 0 ? -1 : 1;
            g.fill(new Ellipse2D.Double(yon > 0 ? 0 : -r * 0.95, -r * 0.1, r * 0.95, r * 0.2));
            g.setTransform(eski);
        }
        g.setColor(new Color(0x9C3F63));
        g.fill(new Ellipse2D.Double(cx - r * 0.1, top - r * 0.22, r * 0.2, r * 0.2));
    }
}
