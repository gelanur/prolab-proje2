/** Bir robotun belli bir andaki değişmez görüntüsü. */
public record RobotGoruntu(int numara, Govde govde, int x, int y, Yon yon,
                           int enerji, int baslangicEnerji, Durum durum) {

    /** Çıktı biçimi: ROBOT 1 KIZAKLI KONUM 11 0 YON E ENERJI 6 DURUM TESLIM */
    public String cikti() {
        return "ROBOT " + numara + " " + govde.ad() + " KONUM " + x + " " + y
                + " YON " + yon + " ENERJI " + enerji + " DURUM " + durum;
    }
}
