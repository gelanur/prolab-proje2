public record RobotGoruntu(int numara, Govde govde, int x, int y, Yon yon,
        int enerji, int baslangicEnerji, Durum durum) {

    public String cikti() {
        return "ROBOT " + numara + " " + govde.ad() + " KONUM " + x + " " + y
                + " YON " + yon + " ENERJI " + enerji + " DURUM " + durum;
    }
}
