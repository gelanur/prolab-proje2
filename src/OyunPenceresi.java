import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/** Pencereyi açar ya da arayüzün ekran görüntüsünü dosyaya yazar. */
public final class OyunPenceresi {

    private OyunPenceresi() { }

    public static void ac(Simulasyon simulasyon) {
        SwingUtilities.invokeLater(() -> {
            JFrame cerceve = new JFrame("Gezegen Postacıları");
            cerceve.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            AnaPanel panel = new AnaPanel(simulasyon);
            cerceve.setContentPane(panel);
            Rectangle ekran = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
            cerceve.setPreferredSize(new Dimension(Math.min(1440, ekran.width), Math.min(1010, ekran.height)));
            cerceve.pack();
            cerceve.setLocationRelativeTo(null);
            cerceve.setVisible(true);
        });
    }

    /** Başsız çalışır: arayüzü verilen karede çizip PNG olarak kaydeder. */
    public static void ekranGoruntusuAl(Simulasyon simulasyon, String yol, int kare) {
        ekranGoruntusuAl(simulasyon, yol, kare, -1);
    }

    /** anim 0..1 verilirse o karenin geçiş animasyonunun o anı çizilir. */
    public static void ekranGoruntusuAl(Simulasyon simulasyon, String yol, int kare, double anim) {
        System.setProperty("java.awt.headless", "true");
        AnaPanel panel = new AnaPanel(simulasyon);
        int w = 1440, h = 960;
        panel.setSize(w, h);
        AnaPanel.yerlestir(panel);
        AnaPanel.yerlestir(panel);
        int hedefKare = kare < 0 ? simulasyon.kareler().size() - 1 : kare;
        BufferedImage resim = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        if (anim < 0) {
            panel.oynatici().karaGit(hedefKare);
        }
        if (anim >= 0) {
            // animasyonu baştan o ana kadar oynat: adım olayları ve parçacıklar oluşsun
            int adet = 14;
            for (int i = 0; i <= adet; i++) {
                panel.oynatici().animasyonAni(hedefKare, anim * i / adet);
                Graphics2D g = resim.createGraphics();
                panel.printAll(g);
                g.dispose();
                try { Thread.sleep(45); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }
        } else {
            Graphics2D g = resim.createGraphics();
            panel.printAll(g);
            g.dispose();
        }
        try {
            ImageIO.write(resim, "png", new File(yol));
            System.err.println("Ekran görüntüsü yazıldı: " + yol);
        } catch (IOException e) {
            System.err.println("Ekran görüntüsü yazılamadı: " + e.getMessage());
        }
    }
}
