import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;

/** Kızaklı gövde: buzun üzerinde buz bitene kadar kayabilir. Kayarken uzar, iki kızak izi ve buz kırığı bırakır. */
public class Kizakli extends Govde {

    private static final Color RENK = new Color(0xF0648C);

    @Override public String ad() { return "KIZAKLI"; }
    @Override public String gorunenAd() { return "Kızaklı"; }
    @Override public String yetenekMetni() { return "kayabilir"; }
    @Override public Color renk() { return RENK; }
    @Override public boolean kayabilir() { return true; }

    @Override
    public void arkaAksesuarCiz(Graphics2D g, double cx, double cy, double r, double faz) {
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

    @Override
    public Poz hareketPozu(AdimBaglami b) {
        double t = b.t();
        boolean kayma = b.adim().mesafe() > 1.5 || b.altinda().kaygan();
        double k = 1 + (kayma ? 0.22 : 0.08) * Math.sin(Math.PI * t);
        Yon y = b.yon();
        return y.dx() != 0 ? new Poz(0, 0, 1, k, 1 / k, 0) : new Poz(0, 0, 1, 1 / k, k, 0);
    }

    @Override
    public double konumIlerlemesi(Adim adim, double t) {
        // uzun kaymada hızlı başlar, yavaşça durur
        return adim.mesafe() > 1.5 ? 1 - (1 - t) * (1 - t) : t;
    }

    @Override
    public void adimSurerken(AdimBaglami b, Efekt.Uretici u) {
        if (b.altinda().kaygan()) {
            Yon y = b.yon();
            double aci = Math.atan2(y.dy(), y.dx());
            for (int i = -1; i <= 1; i += 2) {      // iki kızak izi
                u.ekle(Efekt.Tur.IZ, b.x() - y.dx() * 0.2 + (-y.dy()) * 0.14 * i,
                        b.y() + 0.28 - y.dy() * 0.2 + y.dx() * 0.14 * i,
                        new Color(0xFFFFFF), 0.5, 0, 0, 1300, aci);
            }
            u.ekle(Efekt.Tur.ELMAS, b.x() - y.dx() * 0.3 + rastgele(0.15), b.y() + 0.15 + rastgele(0.15),
                    new Color(0xA9DBF5), 0.06, 0.5, 0, 650, Math.random() * 3);
        }
    }
}
