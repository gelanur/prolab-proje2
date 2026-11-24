import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;

public class BaslikPaneli extends JPanel {          //Başlık paneli, robot sayısı ve kısa açıklama içerir.

    private static final String[] SAYILAR = { "sıfır", "bir", "iki", "üç", "dört", "beş", "altı", "yedi", "sekiz","dokuz" };
    private final int robotSayisi;

    public BaslikPaneli(int robotSayisi) {
        this.robotSayisi = robotSayisi;
        setOpaque(false);
        setPreferredSize(new Dimension(760, 84));
    }

    @Override               //arayüz
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.kaliteAc(g);
        paketSimgesi(g, 4, 8, 46);
        g.setFont(Tema.yazi(java.awt.Font.BOLD, 34f));
        g.setColor(Tema.METIN);
        g.drawString("Gezegen Postacıları", 64, 42);
        g.setFont(Tema.yazi(java.awt.Font.PLAIN, 14.5f));
        g.setColor(Tema.METIN_SOLUK);
        String sayi = robotSayisi >= 1 && robotSayisi <= 9 ? SAYILAR[robotSayisi] : String.valueOf(robotSayisi);
        g.drawString(
                "Aynı komut listesi, " + sayi
                        + " farklı robot gövdesi. Amaç: paketleri sağ kenardaki teslim rampasına ulaştırmak.",
                66, 68);
        g.dispose();
    }

    /** Kurdeleli küçük hediye paketi. */
    private static void paketSimgesi(Graphics2D g, double x, double y, double s) {
        g.setColor(Tema.VURGU);
        g.fill(new RoundRectangle2D.Double(x, y + s * 0.28, s, s * 0.72, 12, 12));
        g.setColor(Tema.VURGU_KOYU);
        g.fill(new RoundRectangle2D.Double(x - 2, y + s * 0.18, s + 4, s * 0.22, 10, 10));
        g.setColor(Tema.BEYAZ);
        g.fill(new RoundRectangle2D.Double(x + s * 0.43, y + s * 0.18, s * 0.14, s * 0.82, 4, 4));
        Path2D fiyonk = new Path2D.Double();
        fiyonk.moveTo(x + s * 0.5, y + s * 0.18);
        fiyonk.curveTo(x + s * 0.2, y - s * 0.12, x + s * 0.05, y + s * 0.12, x + s * 0.5, y + s * 0.18);
        fiyonk.curveTo(x + s * 0.95, y + s * 0.12, x + s * 0.8, y - s * 0.12, x + s * 0.5, y + s * 0.18);
        g.setColor(Tema.BEYAZ);
        g.fill(fiyonk);
    }
}
