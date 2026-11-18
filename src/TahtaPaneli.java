import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;

/** Haritayı, zeminleri, robot izlerini, adım adım hareketi ve efektleri çizer. */
public class TahtaPaneli extends JPanel {

    /** Kısa ömürlü efekt parçacığı (duman, kıvılcım, halka, iz...). */
    private static final class Parcacik {
        final Efekt.Tur tur;
        final double x, y, boyut, yukselme, buyume, aci;
        final Color renk;
        final long dogum;
        final double omurNs;

        Parcacik(Efekt.Tur tur, double x, double y, Color renk, double boyut, double yukselme,
                 double buyume, int omurMs, double aci, long dogum) {
            this.tur = tur; this.x = x; this.y = y; this.renk = renk; this.boyut = boyut;
            this.yukselme = yukselme; this.buyume = buyume; this.aci = aci; this.dogum = dogum;
            this.omurNs = omurMs * 1_000_000.0;
        }
    }

    private final Oynatici oynatici;
    private final Harita harita;
    private final List<Parcacik> parcaciklar = new ArrayList<>();
    private final double[] faz;
    private long sonCizim = System.nanoTime();
    private long sonSurerken = 0;
    private int olayKare = -1;
    private int olayAdim = -1;

    private final Efekt.Uretici uretici = (tur, x, y, renk, boyut, yukselme, buyume, omurMs, aci) -> {
        if (parcaciklar.size() < 600) {
            parcaciklar.add(new Parcacik(tur, x, y, renk, boyut, yukselme, buyume, omurMs, aci, System.nanoTime()));
        }
    };

    public TahtaPaneli(Oynatici oynatici) {
        this.oynatici = oynatici;
        this.harita = oynatici.simulasyon().dunya().harita();
        setOpaque(false);
        setPreferredSize(new Dimension(760, 520));
        faz = new double[oynatici.robotSayisi()];
    }

    /** Hâlâ ekranda sönmekte olan parçacık var mı? (zamanlayıcı çizmeye devam etsin diye) */
    public boolean parcacikVar() {
        return !parcaciklar.isEmpty();
    }

    private Zemin zemin(double px, double py) {
        int x = Math.max(0, Math.min(harita.genislik() - 1, (int) Math.round(px)));
        int y = Math.max(0, Math.min(harita.yukseklik() - 1, (int) Math.round(py)));
        return harita.zemin(x, y);
    }

    private static double[] konumHesapla(Govde govde, Adim a, double t) {
        double p = Math.max(0, Math.min(1, govde.konumIlerlemesi(a, t)));
        return new double[]{a.sx() + (a.tx() - a.sx()) * p, a.sy() + (a.ty() - a.sy()) * p};
    }

    /** Adım başlangıç/bitiş olaylarını tetikler (her adım için bir kez). */
    private void olaylariIsle(int kare, Govde govde, List<Adim> adimlar, int idx, boolean bitti) {
        if (bitti) {
            if (olayKare == kare) {
                for (int i = Math.max(0, olayAdim); i < adimlar.size(); i++) {
                    adimBitir(govde, adimlar.get(i));
                }
            }
            olayKare = kare;
            olayAdim = adimlar.size();
            return;
        }
        if (olayKare != kare) {
            olayKare = kare;
            olayAdim = -1;
        }
        while (olayAdim < idx) {
            if (olayAdim >= 0) {
                adimBitir(govde, adimlar.get(olayAdim));
            }
            olayAdim++;
            adimBaslat(govde, adimlar.get(olayAdim));
        }
    }

    private void adimBaslat(Govde govde, Adim a) {
        AdimBaglami b = new AdimBaglami(a, 0, a.sx(), a.sy(), zemin(a.sx(), a.sy()));
        Yon y = a.yonOnce();
        switch (a.tur()) {
            case ILERI, SAVRULDU -> govde.adimBasladi(b, uretici);
            case ENGELLENDI -> {            // çarpma kıvılcımı
                uretici.ekle(Efekt.Tur.YILDIZ, a.sx() + y.dx() * 0.42, a.sy() + y.dy() * 0.42,
                        new Color(0xFF4FA3), 0.10, 0.2, 0.6, 600, 0.4);
                uretici.ekle(Efekt.Tur.YILDIZ, a.sx() + y.dx() * 0.38 + 0.1, a.sy() + y.dy() * 0.38 - 0.1,
                        new Color(0xFFE066), 0.07, 0.2, 0.6, 500, 1.2);
            }
            case ENERJISIZ -> uretici.ekle(Efekt.Tur.BULUT, a.sx(), a.sy() - 0.3,
                    new Color(0xBFB3C0), 0.12, 0.3, 1.2, 900, 0);
            default -> { }
        }
    }

    private void adimBitir(Govde govde, Adim a) {
        if (a.tur() == Adim.Tur.ILERI || a.tur() == Adim.Tur.SAVRULDU) {
            AdimBaglami b = new AdimBaglami(a, 1, a.tx(), a.ty(), zemin(a.tx(), a.ty()));
            govde.adimBitti(b, uretici);
            if (a.tur() == Adim.Tur.ILERI) {
                zemin(a.tx(), a.ty()).girisEfektiUret(uretici, a.tx(), a.ty());
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.kaliteAc(g);
        int w = getWidth(), h = getHeight();
        int etiket = 26, pad = 14;
        double hucre = Math.min((w - 2.0 * pad - etiket) / harita.genislik(),
                (h - 2.0 * pad - etiket) / harita.yukseklik());
        hucre = Math.floor(hucre);
        double tw = hucre * harita.genislik(), th = hucre * harita.yukseklik();
        double ox = (w - tw - etiket) / 2.0 + etiket;
        double oy = (h - th - etiket) / 2.0 + etiket;

        // kart
        Shape kart = new RoundRectangle2D.Double(ox - etiket - 8, oy - etiket - 8, tw + etiket + 16, th + etiket + 16, 26, 26);
        g.setColor(Tema.KART);
        g.fill(kart);
        g.setColor(Tema.KART_KENAR);
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{7f, 6f}, 0f));
        g.draw(kart);

        // eksen numaraları
        g.setFont(Tema.mono(java.awt.Font.PLAIN, (float) Math.max(10, Math.min(13, hucre * 0.28))));
        g.setColor(Tema.METIN_SOLUK);
        FontMetrics fm = g.getFontMetrics();
        for (int x = 0; x < harita.genislik(); x++) {
            String s = String.valueOf(x);
            g.drawString(s, (float) (ox + x * hucre + (hucre - fm.stringWidth(s)) / 2), (float) (oy - 9));
        }
        for (int y = 0; y < harita.yukseklik(); y++) {
            String s = String.valueOf(y);
            g.drawString(s, (float) (ox - 10 - fm.stringWidth(s)), (float) (oy + y * hucre + (hucre + fm.getAscent()) / 2 - 3));
        }

        // zeminler
        double bosluk = Math.max(2, hucre * 0.045);
        double yaricap = hucre * 0.22;
        for (int y = 0; y < harita.yukseklik(); y++) {
            for (int x = 0; x < harita.genislik(); x++) {
                Zemin z = harita.zemin(x, y);
                double cx = ox + x * hucre + bosluk / 2, cy = oy + y * hucre + bosluk / 2;
                double s = hucre - bosluk;
                RoundRectangle2D hucreSekli = new RoundRectangle2D.Double(cx, cy, s, s, yaricap, yaricap);
                g.setColor(z.renk());
                g.fill(hucreSekli);
                Graphics2D gi = (Graphics2D) g.create();
                gi.clip(hucreSekli);
                z.ikonCiz(gi, cx, cy, s);
                gi.dispose();
                if (z.sembol() == '.') {
                    g.setColor(Tema.alfa(Tema.KART_KENAR, 120));
                    g.setStroke(new BasicStroke(1f));
                    g.draw(hucreSekli);
                }
            }
        }

        // başlangıç hücreleri
        List<Kare> kareler = oynatici.simulasyon().kareler();
        Kare ilk = kareler.get(0);
        g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{4f, 5f}, 0f));
        g.setColor(Tema.alfa(Tema.VURGU_KOYU, 150));
        for (RobotGoruntu r : ilk.robotlar()) {
            double cx = ox + (r.x() + 0.5) * hucre, cy = oy + (r.y() + 0.5) * hucre;
            double rr = hucre * 0.36;
            g.draw(new Ellipse2D.Double(cx - rr, cy - rr, rr * 2, rr * 2));
        }

        // zaman
        long simdi = System.nanoTime();
        double dtMs = Math.min(100, (simdi - sonCizim) / 1_000_000.0);
        sonCizim = simdi;

        // durum: hangi karedeyiz, aktif robotun hangi adımındayız
        int simdiki = oynatici.kare();
        Kare kare = kareler.get(simdiki);
        List<RobotGoruntu> bu = kare.robotlar();
        List<RobotGoruntu> once = kareler.get(Math.max(0, simdiki - 1)).robotlar();
        int n = bu.size();
        int aktif = kare.robotNo() - 1;
        List<Adim> adimlar = kare.adimlar();
        double anim = oynatici.anim();
        boolean oynuyor = anim < 1.0 && simdiki > 0 && aktif >= 0 && aktif < n && !adimlar.isEmpty();
        int adimNo = 0;
        double t = 1;
        Adim adim = null;
        if (oynuyor) {
            double d = anim * adimlar.size();
            adimNo = Math.min(adimlar.size() - 1, (int) d);
            t = Math.min(1.0, d - adimNo);
            adim = adimlar.get(adimNo);
        }
        if (simdiki > 0 && aktif >= 0 && aktif < n) {
            olaylariIsle(simdiki, bu.get(aktif).govde(), adimlar, adimNo, !oynuyor);
        }

        // aktif robotun anlık konumu, yönü ve pozu
        double[] aktifKonum = null;
        Govde.Poz aktifPoz = Govde.Poz.DUZ;
        Yon aktifYon = null;
        if (oynuyor) {
            Govde govde = bu.get(aktif).govde();
            aktifKonum = konumHesapla(govde, adim, t);
            aktifYon = adim.tur() == Adim.Tur.DON && t >= 0.5 ? adim.yonSonra() : adim.yonOnce();
            Zemin altinda = zemin(aktifKonum[0], aktifKonum[1]);
            AdimBaglami b = new AdimBaglami(adim, t, aktifKonum[0], aktifKonum[1], altinda);
            boolean yuruyor = adim.tur() == Adim.Tur.ILERI || adim.tur() == Adim.Tur.SAVRULDU;
            Govde.Poz p = yuruyor ? govde.hareketPozu(b) : Govde.Poz.DUZ;
            aktifPoz = genelPoz(adim, t, p);
            if (yuruyor) {
                faz[aktif] += dtMs * 0.02;
                if (simdi - sonSurerken > 45_000_000L) {
                    sonSurerken = simdi;
                    govde.adimSurerken(b, uretici);
                }
            }
        }

        // izler
        int sonIz = oynuyor ? simdiki - 1 : simdiki;
        for (int i = 0; i < n; i++) {
            List<double[]> nokta = new ArrayList<>();
            for (int k = 0; k <= sonIz; k++) {
                RobotGoruntu r = kareler.get(k).robotlar().get(i);
                if (nokta.isEmpty() || nokta.get(nokta.size() - 1)[0] != r.x() || nokta.get(nokta.size() - 1)[1] != r.y()) {
                    nokta.add(new double[]{r.x(), r.y()});
                }
            }
            if (oynuyor && i == aktif) {
                double[] son = nokta.get(nokta.size() - 1);
                if (Math.abs(son[0] - aktifKonum[0]) > 0.01 || Math.abs(son[1] - aktifKonum[1]) > 0.01) {
                    nokta.add(aktifKonum);
                }
            }
            if (nokta.size() < 2) {
                continue;
            }
            Color renk = bu.get(i).govde().renk();
            double kayma = (i - (n - 1) / 2.0) * Math.max(1.5, hucre * 0.035);
            Path2D yol = new Path2D.Double();
            for (int k = 0; k < nokta.size(); k++) {
                double px = ox + (nokta.get(k)[0] + 0.5) * hucre + kayma;
                double py = oy + (nokta.get(k)[1] + 0.5) * hucre + kayma;
                if (k == 0) {
                    yol.moveTo(px, py);
                } else {
                    yol.lineTo(px, py);
                }
            }
            g.setStroke(new BasicStroke((float) Math.max(3, hucre * 0.08), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(Tema.alfa(Tema.koyulastir(renk, 0.05), 140));
            g.draw(yol);
        }

        // parçacıklar (robotların altında)
        for (int k = parcaciklar.size() - 1; k >= 0; k--) {
            Parcacik pc = parcaciklar.get(k);
            double f = (simdi - pc.dogum) / pc.omurNs;
            if (f >= 1) {
                parcaciklar.remove(k);
                continue;
            }
            parcacikCiz(g, pc, f, ox, oy, hucre);
        }

        // robotlar
        for (int i = 0; i < n; i++) {
            RobotGoruntu r = bu.get(i);
            boolean buAktif = oynuyor && i == aktif;
            double px = buAktif ? aktifKonum[0] : r.x();
            double py = buAktif ? aktifKonum[1] : r.y();
            double cx = ox + (px + 0.5) * hucre, cy = oy + (py + 0.5) * hucre;
            Yon yon = buAktif ? aktifYon : r.yon();
            Durum durum = buAktif ? once.get(i).durum() : r.durum();    // varınca tik/gri çıksın
            double olcek = 1.0;
            if (durum == Durum.TESLIM) {
                int sira = 0;
                for (int j = 0; j < i; j++) {
                    RobotGoruntu o = bu.get(j);
                    if (o.durum() == Durum.TESLIM && o.x() == r.x() && o.y() == r.y()) {
                        sira++;
                    }
                }
                if (sira > 0) {
                    cx += (sira % 2 == 1 ? -1 : 1) * hucre * 0.14 * ((sira + 1) / 2);
                    olcek = 0.85;
                }
            }
            RobotCizim.ciz(g, r.govde(), r.numara(), yon, durum, cx, cy, hucre, olcek,
                    buAktif ? aktifPoz : Govde.Poz.DUZ, faz[i]);
        }
        g.dispose();
    }

    /** Engel, dönüş ve enerji bitişi gibi yerinde adımlar için ortak poz. */
    private static Govde.Poz genelPoz(Adim a, double t, Govde.Poz p) {
        double s = Math.sin(Math.PI * t);
        switch (a.tur()) {
            case ENGELLENDI: {
                Yon y = a.yonOnce();
                double vur = 0.16 * s;
                return new Govde.Poz(p.dx() + y.dx() * vur, p.dy() + y.dy() * vur, p.alfa(),
                        y.dx() != 0 ? 1 - 0.14 * s : 1 + 0.10 * s, y.dx() != 0 ? 1 + 0.10 * s : 1 - 0.14 * s, 0);
            }
            case DON: {
                int yon = a.yonSonra() == a.yonOnce().sag() ? 1 : -1;
                return new Govde.Poz(0, -0.06 * s, 1, 1 + 0.06 * s, 1 + 0.06 * s, yon * 0.35 * Math.sin(2 * Math.PI * t));
            }
            case ENERJISIZ:
                return new Govde.Poz(0.03 * Math.sin(t * 24) * (1 - t), 0.05 * t, 1, 1 + 0.06 * t, 1 - 0.10 * t, 0);
            default:
                return p;
        }
    }

    private void parcacikCiz(Graphics2D g0, Parcacik pc, double f, double ox, double oy, double hucre) {
        Graphics2D g = (Graphics2D) g0.create();
        double yas = f * pc.omurNs / 1e9;
        double px = ox + (pc.x + 0.5) * hucre;
        double py = oy + (pc.y + 0.5 - pc.yukselme * yas) * hucre;
        double b = pc.boyut * hucre * (1 + pc.buyume * f);
        int a = (int) Math.max(0, Math.min(255, pc.renk.getAlpha() * (1 - f * f)));
        Color c = Tema.alfa(pc.renk, a);
        g.setColor(c);
        switch (pc.tur) {
            case BULUT -> {
                g.fill(new Ellipse2D.Double(px - b, py - b, b * 2, b * 2));
                g.setColor(Tema.alfa(Color.WHITE, a / 3));
                g.fill(new Ellipse2D.Double(px - b * 0.6, py - b * 0.7, b * 0.9, b * 0.9));
            }
            case YILDIZ -> {
                double s = b * (1 - 0.5 * f);
                g.translate(px, py);
                g.rotate(pc.aci + f * 3);
                Path2D p = new Path2D.Double();
                p.moveTo(0, -s * 1.6);
                p.quadTo(0, 0, s * 1.6, 0);
                p.quadTo(0, 0, 0, s * 1.6);
                p.quadTo(0, 0, -s * 1.6, 0);
                p.quadTo(0, 0, 0, -s * 1.6);
                g.fill(p);
            }
            case ELMAS -> {
                g.translate(px, py + 0.25 * hucre * f * f);
                g.rotate(pc.aci + f * 4);
                Path2D p = new Path2D.Double();
                p.moveTo(0, -b * 1.5);
                p.lineTo(b, 0);
                p.lineTo(0, b * 1.5);
                p.lineTo(-b, 0);
                p.closePath();
                g.fill(p);
                g.setColor(Tema.alfa(Color.WHITE, a));
                g.draw(p);
            }
            case HALKA -> {
                float kalin = (float) Math.max(1.5, hucre * 0.045 * (1 - f));
                g.setStroke(new BasicStroke(kalin));
                g.draw(new Ellipse2D.Double(px - b, py - b, b * 2, b * 2));
            }
            case YER_HALKASI -> {
                g.setStroke(new BasicStroke((float) Math.max(1.5, hucre * 0.05 * (1 - f))));
                double yy = py + hucre * 0.28;
                g.draw(new Ellipse2D.Double(px - b, yy - b * 0.38, b * 2, b * 0.76));
            }
            case IZ -> {
                // yerde kalan çizgi: ömrünün ilk yarısında net, sonra söner
                int az = (int) Math.max(0, Math.min(255, pc.renk.getAlpha() * (1 - f)));
                g.setColor(Tema.alfa(pc.renk, az));
                g.setStroke(new BasicStroke((float) Math.max(2, hucre * 0.045), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                double l = pc.boyut * hucre / 2;
                double dx = Math.cos(pc.aci) * l, dy = Math.sin(pc.aci) * l;
                double iy = oy + (pc.y + 0.5) * hucre;
                g.draw(new java.awt.geom.Line2D.Double(px - dx, iy - dy, px + dx, iy + dy));
            }
        }
        g.dispose();
    }
}
