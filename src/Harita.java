/** Zemin ızgarası. Oluşturulduktan sonra değişmez. */
public class Harita {

    private final int genislik;
    private final int yukseklik;
    private final Zemin[][] zeminler;   // [y][x]

    public Harita(int genislik, int yukseklik, Zemin[][] zeminler) {
        this.genislik = genislik;
        this.yukseklik = yukseklik;
        this.zeminler = zeminler;
    }

    public int genislik() { return genislik; }
    public int yukseklik() { return yukseklik; }

    public boolean icerde(int x, int y) {
        return x >= 0 && y >= 0 && x < genislik && y < yukseklik;
    }

    public Zemin zemin(int x, int y) {
        return zeminler[y][x];
    }
}
