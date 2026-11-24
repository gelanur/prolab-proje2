public class GirdiHatasi extends Exception {

    private final String dosya;
    private final int satir;                    //hangi dosyada ve satırda hata oluştuğunu tutar
    private final String neden;

    public GirdiHatasi(String dosya, int satir, String neden) {
        super(dosya + " satır " + satir + ": " + neden);
        this.dosya = dosya;
        this.satir = satir;
        this.neden = neden;
    }

    public String dosya() {
        return dosya;
    }

    public int satir() {
        return satir;
    }

    public String neden() {
        return neden;
    }
}