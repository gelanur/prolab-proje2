import java.util.List;

/**
 * Simülasyonun bir anlık görüntüsü (oynatıcıdaki bir kare).
 * Kare 0 başlangıçtır; sonraki her kare, bir komutu bir robotun yürütmesinin sonucudur.
 */
public record Kare(int komutNo, String komutMetni, int robotNo, String mesaj, List<RobotGoruntu> robotlar,
                   List<Adim> adimlar) {

    public int teslimSayisi() {
        int n = 0;
        for (RobotGoruntu r : robotlar) {
            if (r.durum() == Durum.TESLIM) {
                n++;
            }
        }
        return n;
    }

    public int kalanEnerji() {
        int toplam = 0;
        for (RobotGoruntu r : robotlar) {
            toplam += r.enerji();
        }
        return toplam;
    }
}
