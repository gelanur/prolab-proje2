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
 */
public class Isinlanan extends Govde {

    private static final Color RENK = new Color(0x8E5BD6);

    @Override public String ad() { return "ISINLANAN"; }
    @Override public String gorunenAd() { return "Işınlanan"; }
    @Override public String yetenekMetni() { return "ışınlanabilir"; }
    @Override public Color renk() { return RENK; }
    @Override public boolean isinlanabilir() { return true; }

    @Override
    public void arkaAksesuarCiz(Graphics2D g, double cx, double cy, double r) {
        g.setColor(new Color(0xD9C3F7));
        g.setStroke(new BasicStroke((float) (r * 0.12), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                1f, new float[]{(float) (r * 0.35), (float) (r * 0.3)}, 0f));
        g.draw(new Ellipse2D.Double(cx - r * 1.3, cy - r * 1.3, r * 2.6, r * 2.6));
    }

    @Override
    public void onAksesuarCiz(Graphics2D g, double cx, double cy, double r) {
        g.setColor(new Color(0xFFE066));
        yildiz(g, cx + r * 1.0, cy - r * 1.0, r * 0.38);
        yildiz(g, cx - r * 1.05, cy + r * 0.65, r * 0.26);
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
}
