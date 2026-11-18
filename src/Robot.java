import java.util.ArrayList;
import java.util.List;

/**
 * Bir kargo robotu. Konum, yön, enerji ve durum YALNIZCA bu sınıfın kendi metotlarıyla değişir
 * (alanlar private, dışarıya sadece okuma yöntemleri ve davranış metotları açık).
 * Robot, bulunduğu zeminin kuralını bilmez: gövdesini zemine sorar, dönen Gecis'i uygular.
 */
public class Robot {

    private final int numara;
    private final Govde govde;
    private final int baslangicEnerji;
    private int x;
    private int y;
    private Yon yon = Yon.E;
    private int enerji;
    private Durum durum = Durum.AKTIF;
    private final List<Adim> adimKaydi = new ArrayList<>();   // yalnızca animasyon içindir

    public Robot(int numara, Govde govde, int enerji, int x, int y) {
        this.numara = numara;
        this.govde = govde;
        this.baslangicEnerji = enerji;
        this.enerji = enerji;
        this.x = x;
        this.y = y;
    }

    // ---- Okuma ----
    public int numara() { return numara; }
    public Govde govde() { return govde; }
    public int x() { return x; }
    public int y() { return y; }
    public Yon yon() { return yon; }
    public int enerji() { return enerji; }
    public int baslangicEnerji() { return baslangicEnerji; }
    public Durum durum() { return durum; }
    public boolean aktifMi() { return durum == Durum.AKTIF; }

    /** Haritada hâlâ duran (teslim olup kalkmamış) robot mu? */
    public boolean haritadaMi() { return durum != Durum.TESLIM; }

    // ---- Davranışlar (durumu değiştiren tek yer) ----

    /** 90 derece sağa döner; hareket etmez, enerji harcamaz. */
    public void sagaDon() {
        if (aktifMi()) {
            Yon once = yon;
            yon = yon.sag();
            adimKaydi.add(Adim.dondu(x, y, once, yon));
        }
    }

    /** 90 derece sola döner; hareket etmez, enerji harcamaz. */
    public void solaDon() {
        if (aktifMi()) {
            Yon once = yon;
            yon = yon.sol();
            adimKaydi.add(Adim.dondu(x, y, once, yon));
        }
    }

    /**
     * Bakılan yönde tek adım atmayı dener.
     *
     * @return komutun kalan adımları sürebilecekse true; engel, kesilme, enerji bitmesi ya da
     *         teslim olduysa false (komutun kalanı iptal)
     */
    public boolean adimAt(Dunya dunya) {
        if (!aktifMi()) {
            return false;
        }
        int hx = x + yon.dx();
        int hy = y + yon.dy();
        if (!dunya.harita().icerde(hx, hy) || dunya.robotVar(hx, hy)) {
            adimKaydi.add(Adim.yerinde(Adim.Tur.ENGELLENDI, x, y, yon));   // kenar ya da başka robot
            return false;
        }
        Zemin zemin = dunya.harita().zemin(hx, hy);
        Gecis gecis = zemin.gecisHesapla(govde, dunya.baglam(this));
        if (gecis.engellendi()) {
            adimKaydi.add(Adim.yerinde(Adim.Tur.ENGELLENDI, x, y, yon));
            return false;
        }
        if (gecis.maliyet() > enerji) {                     // adımın bedelini ödeyemiyor
            durum = Durum.ENERJISIZ;
            adimKaydi.add(Adim.yerinde(Adim.Tur.ENERJISIZ, x, y, yon));
            return false;
        }
        int sx = x;
        int sy = y;
        enerji -= gecis.maliyet();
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
        return aktifMi() && !gecis.komutuKes();
    }

    /** Son komutta atılan adımları verir ve kaydı sıfırlar (yalnızca animasyon içindir). */
    public List<Adim> adimKaydiniAl() {
        List<Adim> kopya = new ArrayList<>(adimKaydi);
        adimKaydi.clear();
        return kopya;
    }

    /** Değişmez bir anlık görüntü (oynatıcı ve çıktı için). */
    public RobotGoruntu goruntu() {
        return new RobotGoruntu(numara, govde, x, y, yon, enerji, baslangicEnerji, durum);
    }
}
