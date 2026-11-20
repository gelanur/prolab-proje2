import java.util.Map;

public record Senaryo(Harita harita, int enerji, Map<Integer, Govde> govdeler,
        Map<Integer, int[]> baslangic) {
}
