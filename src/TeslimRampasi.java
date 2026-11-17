import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;

/** Teslim rampası: giren robot 1 enerji öder, paketini teslim eder ve haritadan kalkar. */
public class TeslimRampasi extends Zemin {

    @Override public char sembol() { return 'H'; }
    @Override public String gorunenAd() { return "Teslim rampası"; }
    @Override public String aciklama() {
        return "Giren robot " + Sabitler.RAMPA_MALIYET + " enerji öder, paketini teslim eder ve haritadan kalkar.";
    }
    @Override public Color renk() { return new Color(0xFFE3BF); }

    @Override public boolean teslimNoktasi() { return true; }

    @Override
    public Gecis gecisHesapla(Govde govde, GecisBaglami b) {
        return Gecis.gir(Sabitler.RAMPA_MALIYET, b.hedefX(), b.hedefY()).teslimEdenSe(true);
    }

    @Override
    public void ikonCiz(Graphics2D g, double x, double y, double s) {
        java.awt.Shape eskiKlip = g.getClip();
        g.clip(new Rectangle2D.Double(x, y, s, s));
        g.setColor(new Color(0xFF9EBB));
        g.setStroke(new BasicStroke((float) (s * 0.16), BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER));
        for (double k = -s; k < s * 2; k += s * 0.34) {
            g.draw(new Line2D.Double(x + k, y + s, x + k + s, y));
        }
        g.setClip(eskiKlip);
    }
}
