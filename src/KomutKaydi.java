import java.util.LinkedHashMap;
import java.util.Map;

public final class KomutKaydi {
    @FunctionalInterface
    public interface Uretici {
        Komut uret(String[] arguman, String dosya, int satir) throws GirdiHatasi;
    }

    private static final Map<String, Uretici> KAYIT = new LinkedHashMap<>();

    static {
        KAYIT.put("ILERI", IleriKomutu::uret);
        KAYIT.put("SAG", SagKomutu::uret);
        KAYIT.put("SOL", SolKomutu::uret);
    }

    private KomutKaydi() {
    }

    public static Uretici bul(String ad) {
        return KAYIT.get(ad);
    }
}
