import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.List;
import javax.swing.JPanel;

/** Sağ taraf: zemin rehberi ve robot kartları. */
public class YanPanel extends JPanel {

    private static final int GENISLIK = 500;
    private static final int IKON = 42;
    private static final int ANA_PAD = 18;

    private final Oynatici oynatici;
    private final List<Zemin> zeminler = ZeminKaydi.ornekler();
    private final int rehberYuksekligi;

    public YanPanel(Oynatici oynatici) {
        this.oynatici = oynatici;
        setOpaque(false);
        Graphics2D olcum = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB).createGraphics();
        olcum.setFont(Tema.yazi(java.awt.Font.PLAIN, 12.5f));
        int yuk = 56;
        for (Zemin z : zeminler) {
            yuk += girdiYuksekligi(olcum.getFontMetrics(), z.aciklama());
        }
        yuk += girdiYuksekligi(olcum.getFontMetrics(), "Robot buradan doğuya bakarak başlar.");
        olcum.dispose();
        rehberYuksekligi = yuk;
        int robotlar = 62 + oynatici.robotSayisi() * 62 + 12;
        setPreferredSize(new Dimension(GENISLIK, rehberYuksekligi + robotlar + ANA_PAD * 2));
    }

    private int girdiYuksekligi(FontMetrics fm, String aciklama) {
        int satir = Tema.sar(aciklama, fm, GENISLIK - ANA_PAD * 2 - IKON - 18).size();
        return Math.max(IKON + 6, 22 + satir * 16 + 6);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.kaliteAc(g);
        int w = getWidth();
        Shape kart = new RoundRectangle2D.Double(1, 1, w - 4, getHeight() - 4, 26, 26);
        g.setColor(Tema.KART);
        g.fill(kart);
        g.setColor(Tema.KART_KENAR);
        g.setStroke(new BasicStroke(2f));
        g.draw(kart);

        int x = ANA_PAD;
        int y = ANA_PAD + 8;

        // ---- Zemin rehberi ----
        g.setFont(Tema.yazi(java.awt.Font.BOLD, 22f));
        g.setColor(Tema.METIN);
        g.drawString("Zemin rehberi", x, y + 14);
        y += 38;

        for (Zemin z : zeminler) {
            y = rehberGirdisi(g, x, y, z.gorunenAd(), z.aciklama(), z, false);
        }
        y = rehberGirdisi(g, x, y, "Başlangıç hücresi", "Robot buradan doğuya bakarak başlar.", null, true);

        // ayırıcı
        g.setColor(Tema.KART_KENAR);
        g.setStroke(new BasicStroke(1.5f));
        g.drawLine(x, y + 4, w - ANA_PAD, y + 4);
        y += 28;

        // ---- Robotlar ----
        g.setFont(Tema.yazi(java.awt.Font.BOLD, 22f));
        g.setColor(Tema.METIN);
        g.drawString("Robotlar", x, y + 8);
        y += 28;
        for (RobotGoruntu r : oynatici.simdiki().robotlar()) {
            robotKarti(g, x, y, w - ANA_PAD * 2, r);
            y += 62;
        }
        g.dispose();
    }

    private int rehberGirdisi(Graphics2D g, int x, int y, String ad, String aciklama, Zemin zemin, boolean baslangic) {
        RoundRectangle2D kutu = new RoundRectangle2D.Double(x, y, IKON, IKON, 10, 10);
        if (zemin != null) {
            g.setColor(zemin.renk());
            g.fill(kutu);
            Graphics2D gi = (Graphics2D) g.create();
            gi.clip(kutu);
            zemin.ikonCiz(gi, x, y, IKON);
            gi.dispose();
            g.setColor(Tema.alfa(Tema.KART_KENAR, 200));
            g.setStroke(new BasicStroke(1.2f));
            g.draw(kutu);
        } else {
            g.setColor(Tema.BEYAZ);
            g.fill(kutu);
            g.setColor(Tema.alfa(Tema.VURGU_KOYU, 170));
            g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{4f, 4f}, 0f));
            g.draw(new Ellipse2D.Double(x + 6, y + 6, IKON - 12, IKON - 12));
        }
        int tx = x + IKON + 14;
        g.setFont(Tema.yazi(java.awt.Font.BOLD, 14.5f));
        g.setColor(Tema.METIN);
        g.drawString(ad, tx, y + 14);
        g.setFont(Tema.yazi(java.awt.Font.PLAIN, 12.5f));
        g.setColor(Tema.METIN_SOLUK);
        FontMetrics fm = g.getFontMetrics();
        int ty = y + 31;
        for (String satir : Tema.sar(aciklama, fm, GENISLIK - ANA_PAD * 2 - IKON - 18)) {
            g.drawString(satir, tx, ty);
            ty += 16;
        }
        return y + girdiYuksekligi(fm, aciklama);
    }

    private void robotKarti(Graphics2D g, int x, int y, int genislik, RobotGoruntu r) {
        Color renk = r.govde().renk();
        // sprite
        RobotCizim.ciz(g, r.govde(), r.numara(), r.yon(), Durum.AKTIF, x + 30, y + 30, 66, 0.95);

        int tx = x + 78;
        g.setFont(Tema.yazi(java.awt.Font.BOLD, 17f));
        g.setColor(Tema.koyulastir(renk, 0.22));
        String ad = "R" + r.numara() + "  " + r.govde().gorunenAd();
        g.drawString(ad, tx, y + 18);
        int adW = g.getFontMetrics().stringWidth(ad);
        g.setFont(Tema.yazi(java.awt.Font.PLAIN, 13f));
        g.setColor(Tema.METIN_SOLUK);
        g.drawString(r.govde().yetenekMetni(), tx + adW + 14, y + 18);

        // durum (sağa yaslı)
        g.setFont(Tema.yazi(java.awt.Font.BOLD, 13f));
        String durum = r.durum().aciklama();
        g.setColor(r.durum() == Durum.TESLIM ? Tema.YESIL : r.durum() == Durum.ENERJISIZ ? Tema.KIRMIZI : Tema.METIN_SOLUK);
        int dw = g.getFontMetrics().stringWidth(durum);
        g.drawString(durum, x + genislik - dw, y + 40);

        // enerji çubuğu
        int barX = tx, barY = y + 28, barW = genislik - 78 - dw - 96, barH = 10;
        g.setColor(Tema.BEYAZ);
        g.fill(new RoundRectangle2D.Double(barX, barY, barW, barH, barH, barH));
        double oran = r.baslangicEnerji() == 0 ? 0 : (double) r.enerji() / r.baslangicEnerji();
        if (oran > 0) {
            g.setColor(renk);
            g.fill(new RoundRectangle2D.Double(barX, barY, Math.max(barH, barW * oran), barH, barH, barH));
        }
        g.setFont(Tema.yazi(java.awt.Font.PLAIN, 13f));
        g.setColor(Tema.METIN);
        g.drawString("enerji " + r.enerji(), barX + barW + 12, y + 40);
    }
}
