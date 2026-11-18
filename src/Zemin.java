import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Zeminin soyut üst sınıfı.
 *
 * Her zemin türünün kuralı KENDİ sınıfındadır (gecisHesapla). Kural, gövdenin sınıf adına
 * değil yeteneğine (ucabilir, atlayabilir, kayabilir, isinlanabilir) bakar.
 * Yeni zemin eklemek = bu sınıftan türetmek + ZeminKaydi'na tek satır eklemek;
 * hiçbir gövde sınıfı değişmez.
 */
public abstract class Zemin {

    /** Harita dosyasındaki karakter */
    public abstract char sembol();

    /** Arayüzdeki ad */
    public abstract String gorunenAd();

    /** Arayüzdeki kural açıklaması (maliyetler Sabitler'den okunur) */
    public abstract String aciklama();

    /** Karo rengi */
    public abstract Color renk();

    /** Bu gövde, bu zeminin üzerindeki hücreye girmek isterse ne olur? */
    public abstract Gecis gecisHesapla(Govde govde, GecisBaglami baglam);

    /** Sade düz ikon: (x, y) sol üst, s kenar uzunluğu */
    public abstract void ikonCiz(Graphics2D g, double x, double y, double s);

    // ---- Zemin özellikleri (gövdeye değil zemine ait olgular) ----

    /** Sıçrayan/ışınlanan gibi gövdeler bu zemine inebilir mi? (engel, kaya, göl: hayır) */
    public boolean inebilir() { return true; }

    /** Kayabilen gövde bu zeminde kayar mı? */
    public boolean kaygan() { return false; }

    /** Zorlu zemin mi? (toz, kaya, göl, buz, sakız): robotlar burada efekt bırakır. */
    public boolean zorlu() { return false; }

    /** Normalde geçilemeyen ama süzülerek/ışınlanarak aşılabilen alan mı? (göl) */
    public boolean gecitsizAlan() { return false; }

    /** Girilince paket teslim edilen hücre mi? */
    public boolean teslimNoktasi() { return false; }

    /** Bir robot bu hücreye girdiğinde zeminin kendi görsel efekti (toz, kırık, su dalgası...). */
    public void girisEfektiUret(Efekt.Uretici u, double x, double y) { }

    // ---- Alt sınıfların ortak kullandığı yardımcılar ----

    /** (x, y) hücresine inmek mümkünse maliyetiyle geçiş, değilse engel. */
    protected static Gecis inis(GecisBaglami b, int x, int y, int maliyet) {
        if (!b.icerde(x, y) || b.dolu(x, y) || !b.zemin(x, y).inebilir()) {
            return Gecis.engel();
        }
        return Gecis.gir(maliyet, x, y).teslimEdenSe(b.zemin(x, y).teslimNoktasi());
    }

    /** Aynı türden zemin mi? (göl şeridini taramak için) */
    protected boolean ayniTur(Zemin diger) {
        return diger.sembol() == sembol();
    }
}
