/** SAG: robotu 90 derece sağa döndürür. */
public class SagKomutu implements Komut {

    @Override
    public void uygula(Robot robot, Dunya dunya) {
        robot.sagaDon();
    }

    @Override
    public String metin() {
        return "SAG";
    }

    static Komut uret(String[] arguman, String dosya, int satir) throws GirdiHatasi {
        if (arguman.length != 0) {
            throw new GirdiHatasi(dosya, satir, "SAG komutu argüman almaz");
        }
        return new SagKomutu();
    }
}
