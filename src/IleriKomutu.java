/** ILERI n: en fazla n adım ilerletir. */
public class IleriKomutu implements Komut {

    private final int adim;

    public IleriKomutu(int adim) {
        this.adim = adim;
    }

    @Override
    public void uygula(Robot robot, Dunya dunya) {
        for (int i = 0; i < adim; i++) {
            if (!robot.adimAt(dunya)) {
                break;      // engel, savrulma, yapışma, enerji bitmesi ya da teslim: kalan adımlar iptal
            }
        }
    }

    @Override
    public String metin() {
        return "ILERI " + adim;
    }

    /** komutlar.txt satırından üretici: ILERI n (n: 1-99) */
    static Komut uret(String[] arguman, String dosya, int satir) throws GirdiHatasi {
        if (arguman.length != 1) {
            throw new GirdiHatasi(dosya, satir, "ILERI komutu tam olarak bir sayı ister (ILERI n)");
        }
        if (!arguman[0].matches("\\d{1,9}")) {
            throw new GirdiHatasi(dosya, satir, "ILERI için geçersiz sayı: '" + arguman[0] + "'");
        }
        int n = Integer.parseInt(arguman[0]);
        if (n < Sabitler.ILERI_EN_AZ || n > Sabitler.ILERI_EN_COK) {
            throw new GirdiHatasi(dosya, satir, "ILERI n için n " + Sabitler.ILERI_EN_AZ + "-"
                    + Sabitler.ILERI_EN_COK + " arasında olmalı (verilen: " + n + ")");
        }
        return new IleriKomutu(n);
    }
}
