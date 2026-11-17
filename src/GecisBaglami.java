/**
 * Zeminin karar verirken gördüğü, YALNIZCA OKUNABİLİR dünya görünümü.
 * Zemin sınıfları dünyayı değiştiremez; sadece sorabilir ve bir Gecis döndürür.
 */
public final class GecisBaglami {

    private final Dunya dunya;
    private final int robotX;
    private final int robotY;
    private final Yon yon;

    GecisBaglami(Dunya dunya, int robotX, int robotY, Yon yon) {
        this.dunya = dunya;
        this.robotX = robotX;
        this.robotY = robotY;
        this.yon = yon;
    }

    public int robotX() { return robotX; }
    public int robotY() { return robotY; }
    public Yon yon() { return yon; }

    /** Girilmek istenen hücre */
    public int hedefX() { return robotX + yon.dx(); }
    public int hedefY() { return robotY + yon.dy(); }

    public boolean icerde(int x, int y) { return dunya.harita().icerde(x, y); }

    public Zemin zemin(int x, int y) { return dunya.harita().zemin(x, y); }

    /** Hücrede haritada duran (teslim olmamış) başka bir robot var mı? */
    public boolean dolu(int x, int y) { return dunya.robotVar(x, y); }
}
