import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public final class ZeminKaydi {

    private static final Map<Character, Supplier<Zemin>> KAYIT = new LinkedHashMap<>();

    static {
        KAYIT.put('.', DuzZemin::new);
        KAYIT.put('T', TozFirtinasi::new);
        KAYIT.put('K', KraterliKaya::new);
        KAYIT.put('~', MetanGolu::new);
        KAYIT.put('I', BuzKabugu::new);
        KAYIT.put('X', Engel::new);
        KAYIT.put('H', TeslimRampasi::new);
        KAYIT.put('S', Sakiz::new);
    }

    private ZeminKaydi() {
    }

    public static Zemin olustur(char sembol) {
        Supplier<Zemin> uretici = KAYIT.get(sembol);
        return uretici == null ? null : uretici.get();
    }

    public static List<Zemin> ornekler() {
        List<Zemin> liste = new ArrayList<>();
        for (Supplier<Zemin> s : KAYIT.values()) {
            liste.add(s.get());
        }
        return liste;
    }
}
