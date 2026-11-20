import java.util.List;

public class Oynatici {

    private final Simulasyon simulasyon;
    private final List<Kare> kareler;
    private final int robotSayisi;

    private int kare = 0;
    private double anim = 1.0;
    private boolean oynuyor = false;
    private double bekle = 0;
    private int hiz = 70;
    private boolean kirli = true;

    public Oynatici(Simulasyon simulasyon) {
        this.simulasyon = simulasyon;
        this.kareler = simulasyon.kareler();
        this.robotSayisi = simulasyon.dunya().robotlar().size();
    }

    public Simulasyon simulasyon() {
        return simulasyon;
    }

    public int kare() {
        return kare;
    }

    public int kareSayisi() {
        return kareler.size();
    }

    public Kare simdiki() {
        return kareler.get(kare);
    }

    public double anim() {
        return anim;
    }

    public boolean oynuyor() {
        return oynuyor;
    }

    public int hiz() {
        return hiz;
    }

    public int robotSayisi() {
        return robotSayisi;
    }

    public int komutSayisi() {
        return simulasyon.komutlar().size();
    }

    public void animasyonAni(int k, double a) {
        kare = Math.max(0, Math.min(kareler.size() - 1, k));
        anim = a;
        kirli = true;
    }

    public void karaGit(int k) {
        git(k, false);
    }

    public void hizAyarla(int h) {
        hiz = Math.max(0, Math.min(100, h));
        kirli = true;
    }

    private double adimSuresi() {
        return 380 - hiz * 3.1;
    }

    private double beklemeSuresi() {
        return 420 - hiz * 3.6;
    }

    private double animSuresi() {
        int adim = Math.max(1, simdiki().adimlar().size());
        return Math.max(160, adim * adimSuresi());
    }

    public void basa() {
        git(0, false);
        oynuyor = false;
    }

    public void geri() {
        git(kare - 1, false);
    }

    public void ileri() {
        git(kare + 1, true);
    }

    public void sonrakiKomut() {
        int c = simdiki().komutNo();
        int buKomutunSonu = c * robotSayisi;
        int hedefKomut = (c >= 1 && kare < buKomutunSonu) ? c : c + 1;
        if (hedefKomut > komutSayisi()) {
            git(kareler.size() - 1, false);
        } else {
            git(hedefKomut * robotSayisi, false);
        }
    }

    public void sona() {
        git(kareler.size() - 1, false);
        oynuyor = false;
    }

    public void oynatDuraklat() {
        if (!oynuyor && kare >= kareler.size() - 1) {
            git(0, false);
        }
        oynuyor = !oynuyor;
        bekle = 0;
        kirli = true;
    }

    private void git(int k, boolean animasyonlu) {
        int hedef = Math.max(0, Math.min(kareler.size() - 1, k));
        kirli = true;
        if (hedef == kare) {
            return;
        }
        kare = hedef;
        anim = animasyonlu && !simdiki().adimlar().isEmpty() ? 0.0 : 1.0;
        bekle = anim < 1.0 ? beklemeSuresi() : beklemeSuresi() * 0.35;
    }

    public boolean tik(double ms) {
        boolean degisti = kirli;
        kirli = false;
        if (anim < 1.0) {
            anim = Math.min(1.0, anim + ms / animSuresi());
            degisti = true;
        } else if (oynuyor) {
            bekle -= ms;
            if (bekle <= 0) {
                if (kare < kareler.size() - 1) {
                    git(kare + 1, true);
                } else {
                    oynuyor = false;
                }
                degisti = true;
            }
        }
        return degisti;
    }
}
