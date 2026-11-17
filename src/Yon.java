/** Robotun bakış yönü. Koordinatlar sol üstten başlar: x sağa, y aşağı. */
public enum Yon {
    N(0, -1), E(1, 0), S(0, 1), W(-1, 0);

    private final int dx;
    private final int dy;

    Yon(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    public int dx() { return dx; }
    public int dy() { return dy; }

    /** 90 derece saat yönü: E -> S -> W -> N -> E */
    public Yon sag() { return values()[(ordinal() + 1) % 4]; }

    /** 90 derece saat yönünün tersi */
    public Yon sol() { return values()[(ordinal() + 3) % 4]; }
}
