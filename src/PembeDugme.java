import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;

public class PembeDugme extends JComponent {

    private String metin;
    private final boolean birincil;
    private boolean ustunde;
    private boolean basili;

    public PembeDugme(String metin, boolean birincil, Runnable eylem) {
        this.metin = metin;
        this.birincil = birincil;
        setFont(Tema.yazi(java.awt.Font.BOLD, 14f));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setFocusable(false);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                ustunde = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                ustunde = false;
                basili = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                basili = true;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                boolean tikla = basili && ustunde;
                basili = false;
                repaint();
                if (tikla) {
                    eylem.run();
                }
            }
        });
    }

    public void metinAyarla(String yeni) {
        if (yeni.equals(metin)) {
            return;
        }
        metin = yeni;
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(fm.stringWidth(metin) + 34, 38);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.kaliteAc(g);
        int w = getWidth(), h = getHeight();
        int dy = basili ? 1 : 0;
        Color dolgu;
        Color kenar;
        Color yazi;
        if (birincil) {
            dolgu = ustunde ? Tema.VURGU_KOYU : Tema.VURGU;
            kenar = Tema.VURGU_KOYU;
            yazi = Color.WHITE;
        } else {
            dolgu = ustunde ? Tema.VURGU_ACIK : Tema.BEYAZ;
            kenar = Tema.KART_KENAR;
            yazi = Tema.METIN;
        }
        // alt gölge
        g.setColor(Tema.alfa(Tema.VURGU_KOYU, 45));
        g.fill(new RoundRectangle2D.Double(1, 3 - dy, w - 2, h - 4, 18, 18));
        g.setColor(dolgu);
        g.fill(new RoundRectangle2D.Double(1, 1 + dy, w - 2, h - 5, 18, 18));
        g.setColor(kenar);
        g.draw(new RoundRectangle2D.Double(1, 1 + dy, w - 2, h - 5, 18, 18));
        g.setFont(getFont());
        g.setColor(yazi);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(metin, (w - fm.stringWidth(metin)) / 2f, (h - 4 + fm.getAscent() - fm.getDescent()) / 2f + dy);
        g.dispose();
    }
}
