/** Bir robotun durumu. */
public enum Durum {
    AKTIF("yolda"),
    TESLIM("paketi teslim etti"),
    ENERJISIZ("enerjisi bitti");

    private final String aciklama;

    Durum(String aciklama) { this.aciklama = aciklama; }

    public String aciklama() { return aciklama; }
}
