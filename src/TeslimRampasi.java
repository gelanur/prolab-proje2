import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;

public class TeslimRampasi extends Zemin {

    @Override
    public char sembol() {
        return 'H';
    }

    @Override
    public String gorunenAd() {
        return "Teslim rampası";
    }

    @Override
    public String aciklama() {
        return "Giren robot " + Sabitler.RAMPA_MALIYET + " enerji öder, paketini teslim eder ve haritadan kalkar.";
    }

    @Override                       //ARAYÜZ
    public Color renk() {
        return new Color(0xFFE3BF);
    }

    @Override
    public boolean teslimNoktasi() {
        return true;
    }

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

    @Override
    public void girisEfektiUret(Efekt.Uretici u, double x, double y) {
        Color[] renkler = { new Color(0xFF6FA8), new Color(0xFFD166), new Color(0xB28DFF), new Color(0x6FD3B0) };
        for (int i = 0; i < 12; i++) {
            u.ekle(Efekt.Tur.YILDIZ, x + (Math.random() - 0.5) * 0.8, y + (Math.random() - 0.3) * 0.6,
                    renkler[i % renkler.length], 0.08 + Math.random() * 0.05, 0.9, 0.4, 1000, Math.random() * 3);
        }
    }
}
