import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;

public class Engel extends Zemin {

    @Override
    public char sembol() {
        return 'X';
    }

    @Override
    public String gorunenAd() {
        return "Engel";
    }

    @Override
    public String aciklama() {
        return "Hiçbir robot geçemez.";
    }

    @Override                   //ARAYÜZ
    public Color renk() {
        return new Color(0x7C5E82);
    }

    @Override
    public boolean inebilir() {
        return false;
    }

    @Override
    public Gecis gecisHesapla(Govde govde, GecisBaglami b) {
        return Gecis.engel();
    }

    @Override
    public void ikonCiz(Graphics2D g, double x, double y, double s) {
        Path2D kaya = new Path2D.Double();
        kaya.moveTo(x + s * 0.2, y + s * 0.75);
        kaya.lineTo(x + s * 0.3, y + s * 0.32);
        kaya.lineTo(x + s * 0.5, y + s * 0.2);
        kaya.lineTo(x + s * 0.74, y + s * 0.38);
        kaya.lineTo(x + s * 0.82, y + s * 0.75);
        kaya.closePath();
        g.setColor(new Color(0xA68AAD));
        g.fill(kaya);
        g.setColor(new Color(0xC9B2CF));
        Path2D isik = new Path2D.Double();
        isik.moveTo(x + s * 0.3, y + s * 0.32);
        isik.lineTo(x + s * 0.5, y + s * 0.2);
        isik.lineTo(x + s * 0.5, y + s * 0.75);
        isik.lineTo(x + s * 0.2, y + s * 0.75);
        isik.closePath();
        g.fill(isik);
    }
}
