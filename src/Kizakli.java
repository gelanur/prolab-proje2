import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;

/** Kızaklı gövde: buzun üzerinde buz bitene kadar kayabilir. */
public class Kizakli extends Govde {

    private static final Color RENK = new Color(0xF0648C);

    @Override public String ad() { return "KIZAKLI"; }
    @Override public String gorunenAd() { return "Kızaklı"; }
    @Override public String yetenekMetni() { return "kayabilir"; }
    @Override public Color renk() { return RENK; }
    @Override public boolean kayabilir() { return true; }

    @Override
    public void arkaAksesuarCiz(Graphics2D g, double cx, double cy, double r) {
        double y = cy + r * 1.05;
        Path2D kizak = new Path2D.Double();
        kizak.moveTo(cx - r * 1.2, y - r * 0.28);
        kizak.quadTo(cx - r * 1.3, y, cx - r * 1.0, y);
        kizak.lineTo(cx + r * 1.1, y);
        g.setStroke(new BasicStroke((float) (r * 0.2), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(0xA83A5C));
        g.draw(kizak);
        g.setStroke(new BasicStroke((float) (r * 0.12), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine((int) (cx - r * 0.6), (int) (y - r * 0.05), (int) (cx - r * 0.5), (int) (cy + r * 0.6));
        g.drawLine((int) (cx + r * 0.6), (int) (y - r * 0.05), (int) (cx + r * 0.5), (int) (cy + r * 0.6));
    }
}
