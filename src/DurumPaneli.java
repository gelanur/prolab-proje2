import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import javax.swing.JPanel;

/** Oynatma düğmeleri, sayaçlar, komut listesi ve son adımın açıklaması. */
public class DurumPaneli extends JPanel {

    private final Oynatici oynatici;
    private final PembeDugme[] dugmeler = new PembeDugme[6];
    private final PembeDugme oynat;
    private final HizCubugu hiz;
    private static final int ARA = 8;

    public DurumPaneli(Oynatici o) {
        this.oynatici = o;
        setOpaque(false);
        setLayout(null);
        setPreferredSize(new Dimension(760, 236));

        dugmeler[0] = new PembeDugme("Başa", false, o::basa);
        dugmeler[1] = new PembeDugme("Geri", false, o::geri);
        oynat = new PembeDugme("Oynat", true, o::oynatDuraklat);
        dugmeler[2] = oynat;
        dugmeler[3] = new PembeDugme("İleri", false, o::ileri);
        dugmeler[4] = new PembeDugme("Sonraki komut", false, o::sonrakiKomut);
        dugmeler[5] = new PembeDugme("Sona", false, o::sona);
        for (PembeDugme d : dugmeler) {
            add(d);
        }
        hiz = new HizCubugu(o.hiz(), o::hizAyarla);
        add(hiz);
    }

    @Override
    public void doLayout() {
        int x = 0;
        for (PembeDugme d : dugmeler) {
            Dimension b = d.getPreferredSize();
            d.setBounds(x, 0, b.width, 38);
            x += b.width + ARA;
        }
        hiz.setBounds(x + 34, 0, 150, 38);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.kaliteAc(g);
        oynat.metinAyarla(oynatici.oynuyor() ? "Duraklat" : "Oynat");
        int w = getWidth();

        // "Hız" etiketi
        g.setFont(Tema.yazi(java.awt.Font.PLAIN, 14f));
        g.setColor(Tema.METIN_SOLUK);
        int hizX = hiz.getX() - 30;
        g.drawString("Hız", hizX, 25);

        Kare kare = oynatici.simdiki();
        // kare sayacı
        g.setFont(Tema.yazi(java.awt.Font.PLAIN, 13.5f));
        String kareMetni = "Kare " + (oynatici.kare() + 1) + " / " + oynatici.kareSayisi()
                + (kare.komutNo() > 0 ? "  (komut " + kare.komutNo() + " / " + oynatici.komutSayisi() + ")"
                : "  (başlangıç)");
        g.drawString(kareMetni, 2, 66);

        // büyük sayaçlar
        g.setFont(Tema.yazi(java.awt.Font.BOLD, 56f));
        g.setColor(Tema.VURGU_KOYU);
        String teslim = String.valueOf(kare.teslimSayisi());
        g.drawString(teslim, 2, 128);
        int tw = g.getFontMetrics().stringWidth(teslim);
        g.setFont(Tema.yazi(java.awt.Font.BOLD, 28f));
        g.setColor(Tema.METIN_SOLUK);
        g.drawString(" / " + oynatici.robotSayisi(), 2 + tw, 128);
        g.setFont(Tema.yazi(java.awt.Font.PLAIN, 14f));
        g.drawString("teslim edilen paket", 2, 152);

        g.setFont(Tema.yazi(java.awt.Font.BOLD, 56f));
        g.setColor(Tema.METIN);
        g.drawString(String.valueOf(kare.kalanEnerji()), 212, 128);
        g.setFont(Tema.yazi(java.awt.Font.PLAIN, 14f));
        g.setColor(Tema.METIN_SOLUK);
        g.drawString("kalan enerji toplamı", 212, 152);

        // komut listesi
        int cx0 = 420;
        if (w - cx0 > 160) {
            g.setFont(Tema.yazi(java.awt.Font.BOLD, 14f));
            g.setColor(Tema.METIN);
            g.drawString("Komut listesi", cx0, 84);
            komutlariCiz(g, cx0, 98, w - cx0 - 4, kare.komutNo());
        }

        // açıklama (son olay)
        g.setFont(Tema.yazi(java.awt.Font.PLAIN, 13.5f));
        FontMetrics fm = g.getFontMetrics();
        g.setColor(Tema.METIN);
        int y = 190;
        List<String> satirlar = Tema.sar(kare.mesaj(), fm, w - 6);
        for (int i = 0; i < Math.min(2, satirlar.size()); i++) {
            g.drawString(satirlar.get(i), 2, y + i * 20);
        }
        g.dispose();
    }

    private void komutlariCiz(Graphics2D g, int x0, int y0, int genislik, int simdikiKomut) {
        List<Komut> komutlar = oynatici.simulasyon().komutlar();
        g.setFont(Tema.mono(java.awt.Font.BOLD, 13f));
        FontMetrics fm = g.getFontMetrics();
        int bas = 0;
        int aktif = Math.max(0, simdikiKomut - 1);
        while (bas < aktif) {
            int toplam = 0;
            for (int i = bas; i <= aktif; i++) {
                toplam += fm.stringWidth((i + 1) + " " + komutlar.get(i).metin()) + 24 + 8;
            }
            if (toplam <= genislik - 30) {
                break;
            }
            bas++;
        }
        int x = x0;
        int yuk = 32;
        for (int i = bas; i < komutlar.size(); i++) {
            String s = (i + 1) + " " + komutlar.get(i).metin();
            int cw = fm.stringWidth(s) + 24;
            if (x + cw > x0 + genislik - 22 && i < komutlar.size() - 1 || x + cw > x0 + genislik) {
                g.setColor(Tema.METIN_SOLUK);
                g.drawString("…", x + 2, y0 + 21);
                break;
            }
            boolean simdiki = (i + 1) == simdikiKomut;
            boolean gecmis = (i + 1) < simdikiKomut;
            RoundRectangle2D chip = new RoundRectangle2D.Double(x, y0, cw, yuk, yuk, yuk);
            g.setColor(simdiki ? Tema.VURGU : gecmis ? Tema.VURGU_ACIK : Tema.BEYAZ);
            g.fill(chip);
            g.setColor(simdiki ? Tema.VURGU_KOYU : Tema.KART_KENAR);
            g.draw(chip);
            g.setColor(simdiki ? Color.WHITE : Tema.METIN);
            g.drawString(s, x + 12, y0 + 21);
            x += cw + 8;
        }
        if (bas > 0) {
            g.setColor(Tema.METIN_SOLUK);
            g.setFont(Tema.yazi(java.awt.Font.PLAIN, 12f));
            g.drawString("(" + bas + " komut öncesi gizli)", x0, y0 + yuk + 20);
        }
    }
}
