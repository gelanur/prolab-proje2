public record AdimBaglami(Adim adim, double t, double x, double y, Zemin altinda) {

    public Yon yon() {
        return adim.yonOnce();
    }
}
