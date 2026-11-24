import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;

public class TozFirtinasi extends Zemin {

    @Override
    public char sembol() {
        return 'T';
    }

    @Override
    public String gorunenAd() {
        return "Toz fırtınası";
    }

    @Override
    public String aciklama() {
        return Sabitler.TOZ_MALIYET + " enerji. Uçabilen robot " + Sabitler.TOZ_UCAN_MALIYET
                + " enerjiyle girer ama savrulur: ilerleyemez, komut kesilir.";
    }

    @Override               //ARAYÜZ
    public boolean zorlu() {
        return true;
    }

    @Override
    public Color renk() {
        return new Color(0xF8C9A2);
    }

    @Override
    public Gecis gecisHesapla(Govde govde, GecisBaglami b) {
        if (govde.ucabilir()) {
            return Gecis.yerindeKal(Sabitler.TOZ_UCAN_MALIYET);
        }
        return Gecis.gir(Sabitler.TOZ_MALIYET, b.hedefX(), b.hedefY());
    }

    @Override
    public void ikonCiz(Graphics2D g, double x, double y, double s) {
        g.setColor(new Color(0xD28B5E));
        double[][] noktalar = {
                { 0.22, 0.25, 0.07 }, { 0.55, 0.18, 0.05 }, { 0.78, 0.34, 0.08 },
                { 0.35, 0.52, 0.06 }, { 0.68, 0.62, 0.07 }, { 0.2, 0.78, 0.06 }, { 0.5, 0.82, 0.08 },
                { 0.82, 0.85, 0.045 } };
        for (double[] n : noktalar) {
            double d = s * n[2] * 2;
            g.fill(new Ellipse2D.Double(x + s * n[0] - d / 2, y + s * n[1] - d / 2, d, d));
        }
    }

    @Override
    public void girisEfektiUret(Efekt.Uretici u, double x, double y) {
        for (int i = 0; i < 5; i++) {
            u.ekle(Efekt.Tur.BULUT, x + (Math.random() - 0.5) * 0.6, y + (Math.random() - 0.5) * 0.4,
                    new Color(0xD9B48F), 0.12, 0.25, 1.5, 850, 0);
        }
    }
}
