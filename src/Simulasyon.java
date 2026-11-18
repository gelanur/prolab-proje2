import java.util.ArrayList;
import java.util.List;

/** Komutları sırayla, her komutu robotlar numara sırasıyla yürüterek simüle eder. */
public class Simulasyon {

    private final Dunya dunya;
    private final List<Komut> komutlar;
    private final List<Kare> kareler = new ArrayList<>();

    public Simulasyon(Senaryo senaryo, List<Komut> komutlar) {
        this.dunya = new Dunya(senaryo);
        this.komutlar = komutlar;
    }

    public Dunya dunya() { return dunya; }
    public List<Komut> komutlar() { return komutlar; }
    public List<Kare> kareler() { return kareler; }

    /** Tüm komut listesini yürütür; her adımın görüntüsünü kare olarak saklar. */
    public Simulasyon calistir() {
        kareler.clear();
        kareler.add(new Kare(0, "", 0, "Başlangıç: robotlar doğuya bakarak dizildi.", dunya.goruntuler(), List.of()));
        int komutNo = 0;
        for (Komut komut : komutlar) {
            komutNo++;
            for (Robot robot : dunya.robotlar()) {
                RobotGoruntu once = robot.goruntu();
                komut.uygula(robot, dunya);
                RobotGoruntu sonra = robot.goruntu();
                String mesaj = "Komut " + komutNo + " (" + komut.metin() + "), R" + robot.numara() + " "
                        + robot.govde().ad() + ": " + anlat(once, sonra);
                kareler.add(new Kare(komutNo, komut.metin(), robot.numara(), mesaj, dunya.goruntuler(),
                        robot.adimKaydiniAl()));
            }
        }
        return this;
    }

    private static String anlat(RobotGoruntu once, RobotGoruntu sonra) {
        String konum = "Konum (" + sonra.x() + ", " + sonra.y() + "), enerji " + sonra.enerji();
        if (once.durum() != Durum.AKTIF) {
            return "komutu yürütmedi (" + once.durum().aciklama() + ").";
        }
        if (sonra.durum() == Durum.TESLIM) {
            return "paketi teslim etti. " + konum;
        }
        if (sonra.durum() == Durum.ENERJISIZ) {
            return "enerjisi yetmedi, durdu. " + konum;
        }
        boolean yerDegisti = once.x() != sonra.x() || once.y() != sonra.y();
        if (yerDegisti) {
            return "ilerledi. " + konum;
        }
        if (once.yon() != sonra.yon()) {
            return "döndü, yön " + sonra.yon() + ".";
        }
        return "yerinde kaldı. " + konum;
    }

    // ---- Çıktı ----

    public Kare sonKare() {
        return kareler.get(kareler.size() - 1);
    }

    /** Her robot için bir satır (numara sırasıyla), ardından TESLIM ve KALAN_ENERJI satırları. */
    public List<String> cikti() {
        Kare son = sonKare();
        List<String> satirlar = new ArrayList<>();
        for (RobotGoruntu r : son.robotlar()) {
            satirlar.add(r.cikti());
        }
        satirlar.add("TESLIM " + son.teslimSayisi());
        satirlar.add("KALAN_ENERJI " + son.kalanEnerji());
        return satirlar;
    }
}
