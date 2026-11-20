
public record Adim(Tur tur, int sx, int sy, int tx, int ty, Yon yonOnce, Yon yonSonra,
        boolean yapisti, boolean teslim) {

    public enum Tur {
        ILERI,
        ENGELLENDI,
        SAVRULDU,
        ENERJISIZ,
        DON
    }

    public double mesafe() {
        return Math.abs(tx - sx) + Math.abs(ty - sy);
    }

    static Adim yurudu(int sx, int sy, int tx, int ty, Yon yon, boolean yapisti, boolean teslim) {
        return new Adim(Tur.ILERI, sx, sy, tx, ty, yon, yon, yapisti, teslim);
    }

    static Adim yerinde(Tur tur, int x, int y, Yon yon) {
        return new Adim(tur, x, y, x, y, yon, yon, false, false);
    }

    static Adim dondu(int x, int y, Yon once, Yon sonra) {
        return new Adim(Tur.DON, x, y, x, y, once, sonra, false, false);
    }
}
