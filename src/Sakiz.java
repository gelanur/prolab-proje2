import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;

/**
 * KENDİ EKLEDİĞİMİZ ZEMİN: Sakız (harita karakteri S).
 * Yapışkan zemindir. Uçabilen gövde üzerinden süzülür, atlayabilen gövde sıçrayarak yapışmadan geçer,
 * diğer gövdeler girer ve yapışıp kalır (komutun kalan adımları iptal olur).
 * Kural yalnızca gövde yeteneklerine bakar; hiçbir gövde sınıfı değişmedi.
 */
public class Sakiz extends Zemin {

    @Override public char sembol() { return 'S'; }
    @Override public String gorunenAd() { return "Sakız"; }
    @Override public String aciklama() {
        return Sabitler.SAKIZ_MALIYET + " enerji ve robot yapışır: komut kesilir. Uçabilen "
                + Sabitler.SAKIZ_UCAN_MALIYET + " enerjiyle, atlayabilen " + Sabitler.SAKIZ_SICRAMA_MALIYET
                + " enerjiyle yapışmadan geçer.";
    }
    @Override public boolean zorlu() { return true; }
    @Override public Color renk() { return new Color(0xFF9CCB); }

    @Override
    public Gecis gecisHesapla(Govde govde, GecisBaglami b) {
        if (govde.ucabilir()) {
            return Gecis.gir(Sabitler.SAKIZ_UCAN_MALIYET, b.hedefX(), b.hedefY());
        }
        if (govde.atlayabilir()) {
            return Gecis.gir(Sabitler.SAKIZ_SICRAMA_MALIYET, b.hedefX(), b.hedefY());
        }
        return Gecis.gir(Sabitler.SAKIZ_MALIYET, b.hedefX(), b.hedefY()).komutuKesen();
    }

    @Override
    public void ikonCiz(Graphics2D g, double x, double y, double s) {
        g.setColor(new Color(0xE0529A));
        Path2D leke = new Path2D.Double();
        leke.moveTo(x + s * 0.2, y + s * 0.55);
        leke.curveTo(x + s * 0.1, y + s * 0.3, x + s * 0.4, y + s * 0.15, x + s * 0.6, y + s * 0.25);
        leke.curveTo(x + s * 0.85, y + s * 0.3, x + s * 0.9, y + s * 0.6, x + s * 0.72, y + s * 0.75);
        leke.curveTo(x + s * 0.55, y + s * 0.9, x + s * 0.3, y + s * 0.82, x + s * 0.2, y + s * 0.55);
        g.fill(leke);
        g.setColor(new Color(0xFFD3E8));
        g.fill(new Ellipse2D.Double(x + s * 0.3, y + s * 0.3, s * 0.18, s * 0.12));
        g.setColor(new Color(0xE0529A));
        g.setStroke(new BasicStroke((float) (s * 0.05), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine((int) (x + s * 0.72), (int) (y + s * 0.74), (int) (x + s * 0.86), (int) (y + s * 0.88));
    }

    @Override
    public void girisEfektiUret(Efekt.Uretici u, double x, double y) {
        for (int i = 0; i < 4; i++) {
            u.ekle(Efekt.Tur.HALKA, x + (Math.random() - 0.5) * 0.6, y + (Math.random() - 0.5) * 0.4,
                    new Color(0xFF4FA3), 0.07 + Math.random() * 0.05, 0.3, 1.6, 700, 0);
        }
    }
}
