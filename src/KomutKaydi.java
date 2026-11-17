import java.util.LinkedHashMap;
import java.util.Map;

/** Komut adı -> üretici eşlemesi. Yeni komut için tek satır eklenir. */
public final class KomutKaydi {

    /** Bir komut satırının argümanlarından Komut nesnesi üretir. */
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

    private KomutKaydi() { }

    public static Uretici bul(String ad) {
        return KAYIT.get(ad);
    }
}
