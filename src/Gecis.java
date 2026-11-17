/**
 * Bir zeminin, bir gövde için "bu hücreye girme" isteğine verdiği cevap.
 * Değişmez (immutable) bir değer nesnesidir; robotun durumunu zemin değil robot değiştirir.
 */
public final class Gecis {

    private final boolean engellendi;
    private final int maliyet;
    private final int hedefX;
    private final int hedefY;
    private final boolean hareketVar;
    private final boolean komutuKes;
    private final boolean teslim;

    private Gecis(boolean engellendi, int maliyet, int hedefX, int hedefY,
                  boolean hareketVar, boolean komutuKes, boolean teslim) {
        this.engellendi = engellendi;
        this.maliyet = maliyet;
        this.hedefX = hedefX;
        this.hedefY = hedefY;
        this.hareketVar = hareketVar;
        this.komutuKes = komutuKes;
        this.teslim = teslim;
    }

    /** Geçilemez: robot yerinde kalır, komutun kalan adımları iptal olur, enerji harcanmaz. */
    public static Gecis engel() {
        return new Gecis(true, 0, 0, 0, false, true, false);
    }

    /** Robot (hedefX, hedefY) hücresine maliyet ödeyerek girer. */
    public static Gecis gir(int maliyet, int hedefX, int hedefY) {
        return new Gecis(false, maliyet, hedefX, hedefY, true, false, false);
    }

    /** Robot maliyeti öder ama yerinden oynamaz; komutun kalan adımları iptal olur. */
    public static Gecis yerindeKal(int maliyet) {
        return new Gecis(false, maliyet, 0, 0, false, true, false);
    }

    /** Aynı geçiş, ama girilen hücrede robot yapışıp kalır (komut kesilir). */
    public Gecis komutuKesen() {
        return new Gecis(engellendi, maliyet, hedefX, hedefY, hareketVar, true, teslim);
    }

    /** Aynı geçiş, ama girilen hücre teslim noktasıysa paket teslim edilir. */
    public Gecis teslimEdenSe(boolean teslimNoktasi) {
        return new Gecis(engellendi, maliyet, hedefX, hedefY, hareketVar, komutuKes, teslimNoktasi);
    }

    public boolean engellendi() { return engellendi; }
    public int maliyet() { return maliyet; }
    public int hedefX() { return hedefX; }
    public int hedefY() { return hedefY; }
    public boolean hareketVar() { return hareketVar; }
    public boolean komutuKes() { return komutuKes; }
    public boolean teslim() { return teslim; }
}
