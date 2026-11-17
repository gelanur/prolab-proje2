/** SOL: robotu 90 derece sola döndürür. */
public class SolKomutu implements Komut {

    @Override
    public void uygula(Robot robot, Dunya dunya) {
        robot.solaDon();
    }

    @Override
    public String metin() {
        return "SOL";
    }

    static Komut uret(String[] arguman, String dosya, int satir) throws GirdiHatasi {
        if (arguman.length != 0) {
            throw new GirdiHatasi(dosya, satir, "SOL komutu argüman almaz");
        }
        return new SolKomutu();
    }
}
