import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;

/** Kraterli kaya: uçan 1, atlayan kayanın ardına iner, diğerleri pahalıya geçer. */
public class KraterliKaya extends Zemin {

    @Override public char sembol() { return 'K'; }
    @Override public String gorunenAd() { return "Kraterli kaya"; }
    @Override public String aciklama() {
        return Sabitler.KRATER_MALIYET + " enerji, uçabilen " + Sabitler.KRATER_UCAN_MALIYET
                + ". Atlayabilen robot kayanın ardına iner (" + Sabitler.KRATER_ATLAMA_MALIYET + " enerji).";
    }
    @Override public boolean zorlu() { return true; }
    @Override public Color renk() { return new Color(0xD9C5D6); }

    /** Kaya üzerine atlanıp inilemez. */
    @Override public boolean inebilir() { return false; }

    @Override
    public Gecis gecisHesapla(Govde govde, GecisBaglami b) {
        if (govde.ucabilir()) {
            return Gecis.gir(Sabitler.KRATER_UCAN_MALIYET, b.hedefX(), b.hedefY());
        }
        if (govde.atlayabilir()) {
            int ix = b.hedefX() + b.yon().dx();
            int iy = b.hedefY() + b.yon().dy();
            return inis(b, ix, iy, Sabitler.KRATER_ATLAMA_MALIYET);
        }
        return Gecis.gir(Sabitler.KRATER_MALIYET, b.hedefX(), b.hedefY());
    }

    @Override
    public void ikonCiz(Graphics2D g, double x, double y, double s) {
        g.setStroke(new BasicStroke((float) (s * 0.06), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(0x9A7F99));
        g.draw(new Ellipse2D.Double(x + s * 0.2, y + s * 0.3, s * 0.6, s * 0.4));
        g.setColor(new Color(0xB89BB6));
        g.fill(new Ellipse2D.Double(x + s * 0.3, y + s * 0.4, s * 0.4, s * 0.2));
    }

    @Override
    public void girisEfektiUret(Efekt.Uretici u, double x, double y) {
        for (int i = 0; i < 5; i++) {
            u.ekle(Efekt.Tur.ELMAS, x + (Math.random() - 0.5) * 0.5, y + (Math.random() - 0.5) * 0.3,
                    new Color(0xA68AAD), 0.055, 0.55, 0, 650, Math.random() * 3);
        }
    }
}
