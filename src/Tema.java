import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GraphicsEnvironment;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Pastel şeker pembesi renk ve yazı tipi ayarları. */
public final class Tema {

    private Tema() { }

    public static final Color ARKA = new Color(0xFFF1F6);
    public static final Color KART = new Color(0xFFE3EE);
    public static final Color KART_KENAR = new Color(0xF4B6CF);
    public static final Color METIN = new Color(0x4B2A40);
    public static final Color METIN_SOLUK = new Color(0x9A6F89);
    public static final Color VURGU = new Color(0xFF6FA8);
    public static final Color VURGU_KOYU = new Color(0xE0457F);
    public static final Color VURGU_ACIK = new Color(0xFFC2DA);
    public static final Color BEYAZ = new Color(0xFFFDFE);
    public static final Color YESIL = new Color(0x2DAA7A);
    public static final Color KIRMIZI = new Color(0xD9455F);

    private static final String[] YAZI_ADAYLARI = {"Nunito", "Quicksand", "Poppins", "Inter", "Segoe UI",
            "Helvetica Neue", "DejaVu Sans"};
    private static final String[] MONO_ADAYLARI = {"JetBrains Mono", "Consolas", "Menlo", "DejaVu Sans Mono"};

    private static final String YAZI = bul(YAZI_ADAYLARI, Font.SANS_SERIF);
    private static final String MONO = bul(MONO_ADAYLARI, Font.MONOSPACED);

    private static String bul(String[] adaylar, String yedek) {
        Set<String> var = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String a : adaylar) {
            if (var.contains(a)) {
                return a;
            }
        }
        return yedek;
    }

    public static Font yazi(int stil, float boyut) {
        return new Font(YAZI, stil, 1).deriveFont(stil, boyut);
    }

    public static Font mono(int stil, float boyut) {
        return new Font(MONO, stil, 1).deriveFont(stil, boyut);
    }

    public static Color alfa(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, a)));
    }

    public static Color karistir(Color a, Color b, double t) {
        return new Color(
                (int) Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    public static Color koyulastir(Color c, double t) {
        return karistir(c, new Color(0x3A1B30), t);
    }

    public static Color acillastir(Color c, double t) {
        return karistir(c, Color.WHITE, t);
    }

    public static void kaliteAc(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }

    /** Metni verilen genişliğe sığacak satırlara böler. */
    public static List<String> sar(String metin, FontMetrics fm, int genislik) {
        List<String> satirlar = new ArrayList<>();
        StringBuilder satir = new StringBuilder();
        for (String kelime : metin.split(" ")) {
            String deneme = satir.length() == 0 ? kelime : satir + " " + kelime;
            if (fm.stringWidth(deneme) > genislik && satir.length() > 0) {
                satirlar.add(satir.toString());
                satir = new StringBuilder(kelime);
            } else {
                satir = new StringBuilder(deneme);
            }
        }
        if (satir.length() > 0) {
            satirlar.add(satir.toString());
        }
        return satirlar;
    }
}
