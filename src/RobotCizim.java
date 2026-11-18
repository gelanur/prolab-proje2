import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;

/** Sevimli yuvarlak oyuncak robot çizimi. Gövdeye özgü parçaları Govde kendi çizer. */
public final class RobotCizim {

    private RobotCizim() { }

    /** Yumuşak yer gölgesi. olcek 1 = normal, daha küçük = robot yerden yükselmiş. */
    private static void golgeCiz(Graphics2D g, double cx, double cy, double r, double olcek) {
        g.setColor(new Color(90, 30, 70, (int) (38 * olcek)));
        g.fill(new Ellipse2D.Double(cx - r * 0.95 * olcek, cy + r * 1.0, r * 1.9 * olcek, r * 0.5 * olcek));
    }

    /** Hareket efektiyle (kayma, ölçek, saydamlık, dönüş) çizer. Gölge yerde kalır. */
    public static void ciz(Graphics2D g0, Govde govde, int numara, Yon yon, Durum durum,
                           double cx, double cy, double hucre, double olcek, Govde.Poz poz, double faz) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.kaliteAc(g);
        double r = hucre * 0.29 * olcek;
        double cyGovde = cy - hucre * 0.05 * olcek;
        if (poz.alfa() < 1.0) {
            g.setComposite(AlphaComposite.SrcOver.derive((float) Math.max(0.0, poz.alfa())));
        }
        // gölge yerde: robot yükseldikçe küçülür
        double yukseklik = Math.max(0, -poz.dy());
        golgeCiz(g, cx, cyGovde, r, Math.max(0.35, 1 - yukseklik * 1.6));

        g.translate(poz.dx() * hucre, poz.dy() * hucre);
        g.translate(cx, cy);
        g.scale(poz.olcekX(), poz.olcekY());
        if (poz.aci() != 0) {
            g.rotate(poz.aci());
        }
        g.translate(-cx, -cy);
        govdeCiz(g, govde, numara, yon, durum, cx, cy, hucre, olcek, faz, false);
        g.dispose();
    }

    /**
     * @param cx,cy  hücre merkezi
     * @param hucre  hücre kenarı (çizim bu ölçüye göre ölçeklenir)
     * @param olcek  1.0 normal boy
     */
    public static void ciz(Graphics2D g0, Govde govde, int numara, Yon yon, Durum durum,
                           double cx, double cy, double hucre, double olcek) {
        govdeCiz(g0, govde, numara, yon, durum, cx, cy, hucre, olcek, 0, true);
    }

    private static void govdeCiz(Graphics2D g0, Govde govde, int numara, Yon yon, Durum durum,
                                 double cx, double cy, double hucre, double olcek, double faz, boolean golge) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.kaliteAc(g);
        double r = hucre * 0.29 * olcek;
        cy -= hucre * 0.05 * olcek;
        Color renk = govde.renk();
        if (durum == Durum.ENERJISIZ) {
            renk = Tema.karistir(renk, new Color(0xCFC3CC), 0.55);
        }

        if (golge) {
            golgeCiz(g, cx, cy, r, 1.0);
        }

        govde.arkaAksesuarCiz(g, cx, cy, r, faz);

        // gövde
        Ellipse2D govdeSekli = new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2);
        g.setPaint(new GradientPaint((float) cx, (float) (cy - r), Tema.acillastir(renk, 0.35),
                (float) cx, (float) (cy + r), renk));
        g.fill(govdeSekli);
        g.setColor(Tema.koyulastir(renk, 0.28));
        g.setStroke(new BasicStroke((float) (r * 0.1)));
        g.draw(govdeSekli);

        // kulaklar
        g.setColor(Tema.koyulastir(renk, 0.2));
        g.fill(new Ellipse2D.Double(cx - r * 1.12, cy - r * 0.12, r * 0.3, r * 0.42));
        g.fill(new Ellipse2D.Double(cx + r * 0.82, cy - r * 0.12, r * 0.3, r * 0.42));

        // yüz: bakış yönüne kayan gözler
        double gx = yon.dx() * r * 0.1;
        double gy = yon.dy() * r * 0.1;
        double goz = r * 0.3;
        for (int i = -1; i <= 1; i += 2) {
            double ex = cx + i * r * 0.4 + gx;
            double ey = cy - r * 0.12 + gy;
            g.setColor(Tema.BEYAZ);
            g.fill(new Ellipse2D.Double(ex - goz, ey - goz, goz * 2, goz * 2));
            g.setColor(durum == Durum.ENERJISIZ ? new Color(0x8A7585) : new Color(0x3B1D33));
            double p = goz * 0.52;
            g.fill(new Ellipse2D.Double(ex + yon.dx() * goz * 0.32 - p, ey + yon.dy() * goz * 0.32 - p, p * 2, p * 2));
            g.setColor(Tema.BEYAZ);
            g.fill(new Ellipse2D.Double(ex + yon.dx() * goz * 0.32 - p * 0.1, ey + yon.dy() * goz * 0.32 - p * 0.7,
                    p * 0.55, p * 0.55));
        }
        // yanaklar
        g.setColor(new Color(255, 120, 170, 120));
        g.fill(new Ellipse2D.Double(cx - r * 0.82, cy + r * 0.2, r * 0.34, r * 0.2));
        g.fill(new Ellipse2D.Double(cx + r * 0.48, cy + r * 0.2, r * 0.34, r * 0.2));
        // ağız
        g.setColor(new Color(0x3B1D33));
        g.setStroke(new BasicStroke((float) (r * 0.09), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (durum == Durum.ENERJISIZ) {
            g.draw(new java.awt.geom.Line2D.Double(cx - r * 0.14, cy + r * 0.5, cx + r * 0.14, cy + r * 0.5));
        } else {
            g.draw(new Arc2D.Double(cx - r * 0.2, cy + r * 0.28, r * 0.4, r * 0.3, 200, 140, Arc2D.OPEN));
        }

        govde.onAksesuarCiz(g, cx, cy, r, faz);

        // bakış yönü oku
        Path2D ok = new Path2D.Double();
        double ax = cx + yon.dx() * r * 1.38;
        double ay = cy + yon.dy() * r * 1.38;
        double dx = yon.dx(), dy = yon.dy();
        double yan = r * 0.22, uzun = r * 0.3;
        ok.moveTo(ax + dx * uzun, ay + dy * uzun);
        ok.lineTo(ax - dx * uzun * 0.4 - dy * yan, ay - dy * uzun * 0.4 + dx * yan);
        ok.lineTo(ax - dx * uzun * 0.4 + dy * yan, ay - dy * uzun * 0.4 - dx * yan);
        ok.closePath();
        g.setColor(Tema.BEYAZ);
        g.fill(ok);
        g.setColor(Tema.koyulastir(renk, 0.3));
        g.setStroke(new BasicStroke((float) (r * 0.07), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(ok);

        // numara rozeti
        double br = Math.max(hucre * 0.12 * olcek, 7);
        double bx = cx - r * 1.0, by = cy - r * 1.05;
        g.setColor(Tema.BEYAZ);
        g.fill(new Ellipse2D.Double(bx - br - 1.5, by - br - 1.5, br * 2 + 3, br * 2 + 3));
        g.setColor(Tema.koyulastir(renk, 0.25));
        g.fill(new Ellipse2D.Double(bx - br, by - br, br * 2, br * 2));
        g.setColor(Color.WHITE);
        g.setFont(Tema.yazi(java.awt.Font.BOLD, (float) (br * 1.25)));
        java.awt.FontMetrics fm = g.getFontMetrics();
        String s = String.valueOf(numara);
        g.drawString(s, (float) (bx - fm.stringWidth(s) / 2.0), (float) (by + fm.getAscent() * 0.36));

        // durum rozeti
        double sx = cx + r * 1.0, sy = cy - r * 1.0, sr = br * 0.95;
        if (durum == Durum.TESLIM) {
            g.setColor(Tema.BEYAZ);
            g.fill(new Ellipse2D.Double(sx - sr - 1.5, sy - sr - 1.5, sr * 2 + 3, sr * 2 + 3));
            g.setColor(Tema.YESIL);
            g.fill(new Ellipse2D.Double(sx - sr, sy - sr, sr * 2, sr * 2));
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke((float) (sr * 0.3), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            Path2D tik = new Path2D.Double();
            tik.moveTo(sx - sr * 0.45, sy + sr * 0.02);
            tik.lineTo(sx - sr * 0.1, sy + sr * 0.38);
            tik.lineTo(sx + sr * 0.5, sy - sr * 0.35);
            g.draw(tik);
        } else if (durum == Durum.ENERJISIZ) {
            g.setColor(Tema.BEYAZ);
            g.fill(new Ellipse2D.Double(sx - sr - 1.5, sy - sr - 1.5, sr * 2 + 3, sr * 2 + 3));
            g.setColor(Tema.KIRMIZI);
            g.fill(new Ellipse2D.Double(sx - sr, sy - sr, sr * 2, sr * 2));
            g.setColor(Color.WHITE);
            g.setFont(Tema.yazi(java.awt.Font.BOLD, (float) (sr * 1.4)));
            java.awt.FontMetrics f2 = g.getFontMetrics();
            g.drawString("!", (float) (sx - f2.stringWidth("!") / 2.0), (float) (sy + f2.getAscent() * 0.36));
        }
        g.dispose();
    }
}
