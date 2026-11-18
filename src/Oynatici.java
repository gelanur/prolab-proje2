import java.util.List;

/**
 * Kare kare oynatma durumu: hangi karedeyiz, oynatılıyor mu, geçiş animasyonu nerede.
 * Bir karede aktif robotun attığı her adım (hücre) sırayla oynatılır.
 */
public class Oynatici {

    private final Simulasyon simulasyon;
    private final List<Kare> kareler;
    private final int robotSayisi;

    private int kare = 0;
    private double anim = 1.0;          // 0..1: o karedeki adımların oynatılma ilerlemesi
    private boolean oynuyor = false;
    private double bekle = 0;
    private int hiz = 70;               // 0..100
    private boolean kirli = true;       // ekran yeniden çizilmeli mi?

    public Oynatici(Simulasyon simulasyon) {
        this.simulasyon = simulasyon;
        this.kareler = simulasyon.kareler();
        this.robotSayisi = simulasyon.dunya().robotlar().size();
    }

    public Simulasyon simulasyon() { return simulasyon; }
    public int kare() { return kare; }
    public int kareSayisi() { return kareler.size(); }
    public Kare simdiki() { return kareler.get(kare); }
    public double anim() { return anim; }
    public boolean oynuyor() { return oynuyor; }
    public int hiz() { return hiz; }
    public int robotSayisi() { return robotSayisi; }
    public int komutSayisi() { return simulasyon.komutlar().size(); }

    /** Ekran görüntüsü testi için: kareye gider ve adımların belirli bir anını gösterir. */
    public void animasyonAni(int k, double a) {
        kare = Math.max(0, Math.min(kareler.size() - 1, k));
        anim = a;
        kirli = true;
    }

    /** Doğrudan kareye gider (animasyonsuz). */
    public void karaGit(int k) { git(k, false); }

    public void hizAyarla(int h) { hiz = Math.max(0, Math.min(100, h)); kirli = true; }

    /** Bir adımın süresi (ms): hız arttıkça kısalır. */
    private double adimSuresi() { return 380 - hiz * 3.1; }

    /** Kareler arası bekleme (ms) */
    private double beklemeSuresi() { return 420 - hiz * 3.6; }

    /** Bu karenin animasyon süresi: adım sayısı kadar uzar. */
    private double animSuresi() {
        int adim = Math.max(1, simdiki().adimlar().size());
        return Math.max(160, adim * adimSuresi());
    }

    // ---- Denetimler ----
    public void basa() { git(0, false); oynuyor = false; }

    /** Geri giderken animasyon oynatılmaz, kare doğrudan gösterilir. */
    public void geri() { git(kare - 1, false); }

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
        kirli = true;
    }

    private void git(int k, boolean animasyonlu) {
        int hedef = Math.max(0, Math.min(kareler.size() - 1, k));
        kirli = true;
        if (hedef == kare) {
            return;
        }
        kare = hedef;
        // hareketi olmayan kare (robot zaten teslim ya da enerjisiz) beklemeden geçilir
        anim = animasyonlu && !simdiki().adimlar().isEmpty() ? 0.0 : 1.0;
        bekle = anim < 1.0 ? beklemeSuresi() : beklemeSuresi() * 0.35;
    }

    /** Zamanlayıcıdan çağrılır. Bir şey değiştiyse true döner. */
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
