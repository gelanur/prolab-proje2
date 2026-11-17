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

/** Haritayı, zeminleri, robot izlerini ve robotları çizer. */
public class TahtaPaneli extends JPanel {

    private final Oynatici oynatici;
    private final Harita harita;

    public TahtaPaneli(Oynatici oynatici) {
        this.oynatici = oynatici;
        this.harita = oynatici.simulasyon().dunya().harita();
        setOpaque(false);
        setPreferredSize(new Dimension(760, 520));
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
        Kare ilk = oynatici.simulasyon().kareler().get(0);
        g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{4f, 5f}, 0f));
        g.setColor(Tema.alfa(Tema.VURGU_KOYU, 150));
        for (RobotGoruntu r : ilk.robotlar()) {
            double cx = ox + (r.x() + 0.5) * hucre, cy = oy + (r.y() + 0.5) * hucre;
            double rr = hucre * 0.36;
            g.draw(new Ellipse2D.Double(cx - rr, cy - rr, rr * 2, rr * 2));
        }

        // izler
        List<Kare> kareler = oynatici.simulasyon().kareler();
        int simdiki = oynatici.kare();
        double t = oynatici.yumusak();
        List<RobotGoruntu> bu = kareler.get(simdiki).robotlar();
        List<RobotGoruntu> once = oynatici.onceki().robotlar();
        int n = bu.size();
        for (int i = 0; i < n; i++) {
            List<double[]> nokta = new ArrayList<>();
            for (int k = 0; k <= simdiki; k++) {
                RobotGoruntu r = kareler.get(k).robotlar().get(i);
                if (nokta.isEmpty() || nokta.get(nokta.size() - 1)[0] != r.x() || nokta.get(nokta.size() - 1)[1] != r.y()) {
                    nokta.add(new double[]{r.x(), r.y()});
                }
            }
            // animasyon sırasında iz, robotla birlikte uzar
            boolean hareketli = oynatici.anim() < 1.0
                    && (once.get(i).x() != bu.get(i).x() || once.get(i).y() != bu.get(i).y());
            if (hareketli && nokta.size() >= 2) {
                nokta.set(nokta.size() - 1, konum(i, bu, once, t));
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

        // robotlar: önce haritadakiler, teslim edilenler üstte küçük
        for (int i = 0; i < n; i++) {
            RobotGoruntu r = bu.get(i);
            double[] p = konum(i, bu, once, t);
            double cx = ox + (p[0] + 0.5) * hucre, cy = oy + (p[1] + 0.5) * hucre;
            double olcek = 1.0;
            if (r.durum() == Durum.TESLIM) {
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
            RobotCizim.ciz(g, r.govde(), r.numara(), r.yon(), r.durum(), cx, cy, hucre, olcek);
        }
        g.dispose();
    }

    /** Animasyon sırasında robotun (ara) konumu. */
    private double[] konum(int i, List<RobotGoruntu> bu, List<RobotGoruntu> once, double t) {
        RobotGoruntu b = bu.get(i);
        if (oynatici.anim() >= 1.0) {
            return new double[]{b.x(), b.y()};
        }
        RobotGoruntu o = oynatici.onceki().robotlar().get(i);
        return new double[]{o.x() + (b.x() - o.x()) * t, o.y() + (b.y() - o.y()) * t};
    }
}
