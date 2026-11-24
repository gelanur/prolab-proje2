import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.function.IntConsumer;
import javax.swing.JComponent;

public class HizCubugu extends JComponent {

    private int deger;
    private final IntConsumer degisti;

    public HizCubugu(int baslangic, IntConsumer degisti) {
        this.deger = baslangic;
        this.degisti = degisti;
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        MouseAdapter fare = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                ayarla(e.getX());
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                ayarla(e.getX());
            }
        };
        addMouseListener(fare);
        addMouseMotionListener(fare);
    }

    private void ayarla(int x) {                            //Hız belirleme
        int kenar = 10;
        double oran = (x - kenar) / (double) (getWidth() - 2 * kenar);
        deger = (int) Math.round(Math.max(0, Math.min(1, oran)) * 100);
        degisti.accept(deger);
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(150, 38);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.kaliteAc(g);
        int w = getWidth(), h = getHeight(), kenar = 10;
        double cy = h / 2.0;
        double px = kenar + (w - 2.0 * kenar) * deger / 100.0;
        g.setColor(Tema.VURGU_ACIK);
        g.fill(new RoundRectangle2D.Double(kenar, cy - 3, w - 2 * kenar, 6, 6, 6));
        g.setColor(Tema.VURGU);
        g.fill(new RoundRectangle2D.Double(kenar, cy - 3, px - kenar, 6, 6, 6));
        g.setColor(Tema.alfa(Tema.VURGU_KOYU, 60));
        g.fill(new Ellipse2D.Double(px - 10, cy - 8, 20, 20));
        g.setColor(Tema.BEYAZ);
        g.fill(new Ellipse2D.Double(px - 9, cy - 10, 18, 18));
        g.setColor(Tema.VURGU_KOYU);
        g.setStroke(new java.awt.BasicStroke(2.2f));
        g.draw(new Ellipse2D.Double(px - 9, cy - 10, 18, 18));
        g.dispose();
    }
}
