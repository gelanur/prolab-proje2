import java.util.Map;

/** harita.txt'nin okunmuş hâli. */
public record Senaryo(Harita harita, int enerji, Map<Integer, Govde> govdeler,
                      Map<Integer, int[]> baslangic) {
}
