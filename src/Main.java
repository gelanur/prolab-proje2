import java.util.ArrayList;
import java.util.List;

/**
 * Gezegen Postacıları.
 *
 * Kullanım:  java Main harita.txt komutlar.txt [--cli] [--png cikti.png [kare]]
 *   --cli          yalnızca metin çıktısı (arayüz açılmaz)
 *   --png dosya    arayüzün ekran görüntüsünü dosyaya yazar (isteğe bağlı kare numarası, varsayılan son kare)
 */
public class Main {

    public static void main(String[] args) {
        List<String> yollar = new ArrayList<>();
        boolean sadeceMetin = false;
        String png = null;
        int pngKare = -1;
        double pngAnim = -1;
        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("--cli")) {
                sadeceMetin = true;
            } else if (args[i].equals("--png") && i + 1 < args.length) {
                png = args[++i];
                if (i + 1 < args.length && args[i + 1].matches("\\d+")) {
                    pngKare = Integer.parseInt(args[++i]);
                }
            } else if (args[i].equals("--anim") && i + 1 < args.length) {
                pngAnim = Double.parseDouble(args[++i]);
            } else {
                yollar.add(args[i]);
            }
        }
        if (yollar.size() != 2) {
            System.err.println("Kullanım: java Main harita.txt komutlar.txt [--cli] [--png cikti.png [kare]]");
            System.exit(2);
        }

        // Her iki dosya da okunur; hata varsa HEPSİ bildirilir ve simülasyon başlatılmaz.
        Senaryo senaryo = null;
        List<Komut> komutlar = null;
        List<String> hatalar = new ArrayList<>();
        try {
            senaryo = HaritaOkuyucu.oku(yollar.get(0));
        } catch (GirdiHatasi e) {
            hatalar.add(e.getMessage());
        }
        try {
            komutlar = KomutOkuyucu.oku(yollar.get(1));
        } catch (GirdiHatasi e) {
            hatalar.add(e.getMessage());
        }
        if (!hatalar.isEmpty()) {
            for (String h : hatalar) {
                System.err.println("HATA " + h);
            }
            System.err.println("Simülasyon başlatılmadı.");
            System.exit(1);
        }

        Simulasyon simulasyon = new Simulasyon(senaryo, komutlar).calistir();
        for (String satir : simulasyon.cikti()) {
            System.out.println(satir);
        }

        if (png != null) {
            OyunPenceresi.ekranGoruntusuAl(simulasyon, png, pngKare, pngAnim);
        } else if (!sadeceMetin && !java.awt.GraphicsEnvironment.isHeadless()) {
            OyunPenceresi.ac(simulasyon);
        }
    }
}
