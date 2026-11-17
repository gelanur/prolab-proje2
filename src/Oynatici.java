import java.util.List;

/** Kare kare oynatma durumu: hangi karedeyiz, oynatılıyor mu, geçiş animasyonu nerede. */
public class Oynatici {

    private final Simulasyon simulasyon;
    private final List<Kare> kareler;
    private final int robotSayisi;

    private int kare = 0;
    private int onceki = 0;
    private double anim = 1.0;          // 0..1: önceki kareden şimdiki kareye geçiş
    private boolean oynuyor = false;
    private double bekle = 0;
    private int hiz = 55;               // 0..100

    public Oynatici(Simulasyon simulasyon) {
        this.simulasyon = simulasyon;
        this.kareler = simulasyon.kareler();
        this.robotSayisi = simulasyon.dunya().robotlar().size();
    }

    public Simulasyon simulasyon() { return simulasyon; }
    public int kare() { return kare; }
    public int kareSayisi() { return kareler.size(); }
    public Kare simdiki() { return kareler.get(kare); }
    public Kare onceki() { return kareler.get(onceki); }
    public double anim() { return anim; }
    public boolean oynuyor() { return oynuyor; }
    public int hiz() { return hiz; }
    public int robotSayisi() { return robotSayisi; }
    public int komutSayisi() { return simulasyon.komutlar().size(); }

    /** Animasyonsuz doğrudan kareye gider (ekran görüntüsü için). */
    public void karaGit(int k) { git(k, false); }

    public void hizAyarla(int h) { hiz = Math.max(0, Math.min(100, h)); }

    /** Kareler arası bekleme (ms) */
    private double beklemeSuresi() { return 900 - hiz * 8.2; }

    private double animSuresi() { return Math.min(380, beklemeSuresi() * 0.75); }

    // ---- Denetimler ----
    public void basa() { git(0, false); oynuyor = false; }

    public void geri() { git(kare - 1, true); }

    public void ileri() { git(kare + 1, true); }

    /** Şu anki komutun sonuna, zaten sonundaysak bir sonraki komutun sonuna atlar. */
    public void sonrakiKomut() {
        int c = simdiki().komutNo();
        int buKomutunSonu = c * robotSayisi;
        int hedefKomut = (c >= 1 && kare < buKomutunSonu) ? c : c + 1;
        if (hedefKomut > komutSayisi()) {
            git(kareler.size() - 1, false);
        } else {
            git(hedefKomut * robotSayisi, false);   // kare = komutNo * robot sayısı: o komutun son robotu
        }
    }

    public void sona() { git(kareler.size() - 1, false); oynuyor = false; }

    public void oynatDuraklat() {
        if (!oynuyor && kare >= kareler.size() - 1) {
            git(0, false);
        }
        oynuyor = !oynuyor;
        bekle = 0;
    }

    private void git(int k, boolean animasyonlu) {
        int hedef = Math.max(0, Math.min(kareler.size() - 1, k));
        if (hedef == kare) {
            return;
        }
        onceki = kare;
        kare = hedef;
        anim = animasyonlu ? 0.0 : 1.0;
        bekle = beklemeSuresi();
    }

    /** Zamanlayıcıdan çağrılır. Bir şey değiştiyse true döner. */
    public boolean tik(double ms) {
        boolean degisti = false;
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

    /** Yumuşak geçiş eğrisi */
    public double yumusak() {
        double t = anim;
        return t * t * (3 - 2 * t);
    }
}
