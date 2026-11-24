import java.awt.Color;
import java.awt.Graphics2D;

public abstract class Zemin {

    public abstract char sembol();

    public abstract String gorunenAd();

    public abstract String aciklama();

    public abstract Color renk();

    public abstract Gecis gecisHesapla(Govde govde, GecisBaglami baglam);                   //geçiş hesaplama

    public abstract void ikonCiz(Graphics2D g, double x, double y, double s);

    public boolean inebilir() {
        return true;
    }

    public boolean kaygan() {
        return false;
    }

    public boolean zorlu() {
        return false;
    }

    public boolean gecitsizAlan() {
        return false;
    }

    public boolean teslimNoktasi() {
        return false;
    }

    public void girisEfektiUret(Efekt.Uretici u, double x, double y) {
    }

    protected static Gecis inis(GecisBaglami b, int x, int y, int maliyet) {
        if (!b.icerde(x, y) || b.dolu(x, y) || !b.zemin(x, y).inebilir()) {
            return Gecis.engel();
        }
        return Gecis.gir(maliyet, x, y).teslimEdenSe(b.zemin(x, y).teslimNoktasi());
    }

    protected boolean ayniTur(Zemin diger) {
        return diger.sembol() == sembol();
    }
}
