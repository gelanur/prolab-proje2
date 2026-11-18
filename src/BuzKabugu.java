import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Line2D;

/** Buz kabuğu: kayabilen robot buz bitene kadar tek adımda kayar. */
public class BuzKabugu extends Zemin {

    @Override public char sembol() { return 'I'; }
    @Override public String gorunenAd() { return "Buz kabuğu"; }
    @Override public String aciklama() {
        return "Kayabilen robot " + Sabitler.BUZ_KAYMA_MALIYET + " enerjiyle buz bitene kadar kayar. Uçabilen "
                + Sabitler.BUZ_UCAN_MALIYET + ", diğerleri " + Sabitler.BUZ_MALIYET + " enerji.";
    }
    @Override public boolean zorlu() { return true; }
    @Override public Color renk() { return new Color(0xCFEBFC); }

    @Override public boolean kaygan() { return true; }

    @Override
    public Gecis gecisHesapla(Govde govde, GecisBaglami b) {
        if (govde.ucabilir()) {
            return Gecis.gir(Sabitler.BUZ_UCAN_MALIYET, b.hedefX(), b.hedefY());
        }
        if (govde.kayabilir()) {
            int x = b.hedefX();
            int y = b.hedefY();
            // Önündeki hücre boşta ve hâlâ buzsa kaymaya devam et
            while (true) {
                int nx = x + b.yon().dx();
                int ny = y + b.yon().dy();
                if (!b.icerde(nx, ny) || b.dolu(nx, ny) || !b.zemin(nx, ny).kaygan()) {
                    break;
                }
                x = nx;
                y = ny;
            }
            return Gecis.gir(Sabitler.BUZ_KAYMA_MALIYET, x, y);
        }
        return Gecis.gir(Sabitler.BUZ_MALIYET, b.hedefX(), b.hedefY());
    }

    @Override
    public void ikonCiz(Graphics2D g, double x, double y, double s) {
        g.setStroke(new BasicStroke((float) (s * 0.07), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(0xFFFFFF));
        g.draw(new Line2D.Double(x + s * 0.3, y + s * 0.7, x + s * 0.55, y + s * 0.3));
        g.draw(new Line2D.Double(x + s * 0.5, y + s * 0.82, x + s * 0.8, y + s * 0.4));
        g.setColor(new Color(0x8CC4EA));
        g.draw(new Line2D.Double(x + s * 0.18, y + s * 0.5, x + s * 0.3, y + s * 0.3));
    }

    @Override
    public void girisEfektiUret(Efekt.Uretici u, double x, double y) {
        for (int i = 0; i < 6; i++) {
            u.ekle(Efekt.Tur.ELMAS, x + (Math.random() - 0.5) * 0.5, y + (Math.random() - 0.5) * 0.3,
                    new Color(0xA9DBF5), 0.06, 0.5, 0, 700, Math.random() * 3);
        }
    }
}
