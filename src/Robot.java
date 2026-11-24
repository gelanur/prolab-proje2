import java.util.ArrayList;
import java.util.List;

public class Robot {

    private final int numara;
    private final Govde govde;
    private final int baslangicEnerji;
    private int x;
    private int y;
    private Yon yon = Yon.E;
    private int enerji;
    private Durum durum = Durum.AKTIF;                  //aktif,teslim,enerjisiz
    private final List<Adim> adimKaydi = new ArrayList<>();             //robotun adım kaydı

    public Robot(int numara, Govde govde, int enerji, int x, int y) {
        this.numara = numara;
        this.govde = govde;
        this.baslangicEnerji = enerji;
        this.enerji = enerji;                           //robotun anlık enerjisi
        this.x = x;
        this.y = y;
    }

    public int numara() {
        return numara;
    }

    public Govde govde() {
        return govde;
    }

    public int x() {
        return x;
    }

    public int y() {
        return y;
    }

    public Yon yon() {
        return yon;
    }

    public int enerji() {
        return enerji;
    }

    public int baslangicEnerji() {
        return baslangicEnerji;
    }

    public Durum durum() {
        return durum;
    }

    public boolean aktifMi() {
        return durum == Durum.AKTIF;
    }

    public boolean haritadaMi() {
        return durum != Durum.TESLIM;
    }

    public void sagaDon() {
        if (aktifMi()) {
            Yon once = yon;
            yon = yon.sag();
            adimKaydi.add(Adim.dondu(x, y, once, yon));
        }
    }

    public void solaDon() {
        if (aktifMi()) {
            Yon once = yon;
            yon = yon.sol();
            adimKaydi.add(Adim.dondu(x, y, once, yon));
        }
    }

    public boolean adimAt(Dunya dunya) {
        if (!aktifMi()) {
            return false;
        }
        int hx = x + yon.dx();
        int hy = y + yon.dy();
        if (!dunya.harita().icerde(hx, hy) || dunya.robotVar(hx, hy)) {    //robot harita dışında veya başka robotun üstünde ise engellendi yaz
            adimKaydi.add(Adim.yerinde(Adim.Tur.ENGELLENDI, x, y, yon));
            return false;
        }
        Zemin zemin = dunya.harita().zemin(hx, hy);
        Gecis gecis = zemin.gecisHesapla(govde, dunya.baglam(this));
        if (gecis.engellendi()) {
            adimKaydi.add(Adim.yerinde(Adim.Tur.ENGELLENDI, x, y, yon));
            return false;
        }
        if (gecis.maliyet() > enerji) {
            durum = Durum.ENERJISIZ;
            adimKaydi.add(Adim.yerinde(Adim.Tur.ENERJISIZ, x, y, yon));
            return false;
        }
        int sx = x;
        int sy = y;
        enerji -= gecis.maliyet();                                  //enerji düşürme
        if (gecis.hareketVar()) {
            x = gecis.hedefX();
            y = gecis.hedefY();
        }
        if (gecis.teslim()) {
            durum = Durum.TESLIM;
        }
        if (gecis.hareketVar()) {
            adimKaydi.add(Adim.yurudu(sx, sy, x, y, yon, gecis.komutuKes(), gecis.teslim()));
        } else {
            adimKaydi.add(Adim.yerinde(Adim.Tur.SAVRULDU, x, y, yon));
        }
        return aktifMi() && !gecis.komutuKes();                     //robot aktif ve komut kesilmediyse true döndür
    }

    public List<Adim> adimKaydiniAl() {
        List<Adim> kopya = new ArrayList<>(adimKaydi);
        adimKaydi.clear();
        return kopya;
    }

    public RobotGoruntu goruntu() {
        return new RobotGoruntu(numara, govde, x, y, yon, enerji, baslangicEnerji, durum);
    }
}
