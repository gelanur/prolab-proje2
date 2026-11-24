import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;

public class MetanGolu extends Zemin {

    @Override
    public char sembol() {
        return '~';
    }

    @Override
    public String gorunenAd() {
        return "Metan gölü";
    }

    @Override
    public String aciklama() {
        return "Uçabilen robot geçer (" + Sabitler.GOL_UCAN_MALIYET + " enerji). Işınlanan gölün ardına ışınlanır ("
                + Sabitler.GOL_ISINLANMA_MALIYET + " enerji). Diğerleri gölün önünde durur.";
    }

    @Override               //ARAYÜZ
    public boolean zorlu() {
        return true;
    }

    @Override
    public boolean gecitsizAlan() {
        return true;
    }

    @Override
    public Color renk() {
        return new Color(0x9FE3D9);
    }

    @Override
    public boolean inebilir() {
        return false;
    }

    @Override
    public Gecis gecisHesapla(Govde govde, GecisBaglami b) {
        if (govde.ucabilir()) {
            return Gecis.gir(Sabitler.GOL_UCAN_MALIYET, b.hedefX(), b.hedefY());
        }
        if (govde.isinlanabilir()) {
            int x = b.hedefX();
            int y = b.hedefY();
            while (b.icerde(x, y) && ayniTur(b.zemin(x, y))) {    // göl şeridinin sonunu bul
                x += b.yon().dx();
                y += b.yon().dy();
            }
            return inis(b, x, y, Sabitler.GOL_ISINLANMA_MALIYET);
        }
        return Gecis.engel();
    }

    @Override      //arayüz
    public void ikonCiz(Graphics2D g, double x, double y, double s) {
        g.setColor(new Color(0x3BA597));
        g.setStroke(new BasicStroke((float) (s * 0.06), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < 3; i++) {
            double yy = y + s * (0.3 + 0.2 * i);
            Path2D dalga = new Path2D.Double();
            dalga.moveTo(x + s * 0.15, yy);
            dalga.curveTo(x + s * 0.3, yy - s * 0.12, x + s * 0.4, yy - s * 0.12, x + s * 0.5, yy);
            dalga.curveTo(x + s * 0.6, yy + s * 0.12, x + s * 0.7, yy + s * 0.12, x + s * 0.85, yy);
            g.draw(dalga);
        }
    }

    @Override
    public void girisEfektiUret(Efekt.Uretici u, double x, double y) {
        u.ekle(Efekt.Tur.YER_HALKASI, x, y + 0.1, new Color(0x2E9E90), 0.16, 0, 2.2, 900, 0);
        u.ekle(Efekt.Tur.YER_HALKASI, x, y + 0.1, new Color(0x7FD6CA), 0.10, 0, 2.6, 1100, 0);
    }
}
