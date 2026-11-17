import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/** Harita + robotlar. Komutlar bu dünyada, robot numarası sırasıyla yürütülür. */
public class Dunya {

    private final Harita harita;
    private final List<Robot> robotlar = new ArrayList<>();

    public Dunya(Senaryo senaryo) {
        this.harita = senaryo.harita();
        for (Map.Entry<Integer, Govde> e : senaryo.govdeler().entrySet()) {
            int no = e.getKey();
            int[] konum = senaryo.baslangic().get(no);
            robotlar.add(new Robot(no, e.getValue(), senaryo.enerji(), konum[0], konum[1]));
        }
        robotlar.sort((a, b) -> Integer.compare(a.numara(), b.numara()));
    }

    public Harita harita() { return harita; }

    public List<Robot> robotlar() { return Collections.unmodifiableList(robotlar); }

    /** (x, y) hücresinde haritada duran bir robot var mı? Teslim olan robotlar haritadan kalkmıştır. */
    public boolean robotVar(int x, int y) {
        for (Robot r : robotlar) {
            if (r.haritadaMi() && r.x() == x && r.y() == y) {
                return true;
            }
        }
        return false;
    }

    /** Zemin kurallarının gördüğü salt okunur görünüm. */
    public GecisBaglami baglam(Robot robot) {
        return new GecisBaglami(this, robot.x(), robot.y(), robot.yon());
    }

    public List<RobotGoruntu> goruntuler() {
        List<RobotGoruntu> liste = new ArrayList<>();
        for (Robot r : robotlar) {
            liste.add(r.goruntu());
        }
        return liste;
    }
}
