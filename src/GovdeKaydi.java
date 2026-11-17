import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** Gövde adı -> gövde üreticisi. Yeni gövde için tek satır eklenir. */
public final class GovdeKaydi {

    private static final Map<String, Supplier<Govde>> KAYIT = new LinkedHashMap<>();

    static {
        KAYIT.put("PALETLI", Paletli::new);
        KAYIT.put("SICRAYAN", Sicrayan::new);
        KAYIT.put("HAVALI", Havali::new);
        KAYIT.put("KIZAKLI", Kizakli::new);
        KAYIT.put("ISINLANAN", Isinlanan::new);   // kendi eklediğimiz gövde
    }

    private GovdeKaydi() { }

    /** Bilinmeyen ad için null döner. */
    public static Govde olustur(String ad) {
        Supplier<Govde> uretici = KAYIT.get(ad);
        return uretici == null ? null : uretici.get();
    }

    public static List<String> adlar() {
        return new ArrayList<>(KAYIT.keySet());
    }
}
