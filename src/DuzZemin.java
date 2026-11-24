import java.awt.Color;
import java.awt.Graphics2D;

public class DuzZemin extends Zemin {

    @Override
    public char sembol() {
        return '.';
    }

    @Override
    public String gorunenAd() {
        return "Düz zemin";
    }

    @Override
    public String aciklama() {
        return "Her gövde için " + Sabitler.DUZ_MALIYET + " enerji.";
    }

    @Override               //ARAYÜZ
    public Color renk() {
        return new Color(0xFFF8FB);
    }

    @Override
    public Gecis gecisHesapla(Govde govde, GecisBaglami b) {
        return Gecis.gir(Sabitler.DUZ_MALIYET, b.hedefX(), b.hedefY());
    }

    @Override
    public void ikonCiz(Graphics2D g, double x, double y, double s) {
    }
}
