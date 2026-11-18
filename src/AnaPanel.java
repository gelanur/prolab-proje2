import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import javax.swing.AbstractAction;
import java.awt.event.ActionEvent;

/** Tüm arayüzü bir araya getirir; zamanlayıcıyı ve klavye kısayollarını yönetir. */
public class AnaPanel extends JPanel {

    private final Oynatici oynatici;
    private final TahtaPaneli tahta;
    private Timer zamanlayici;

    public AnaPanel(Simulasyon simulasyon) {
        this.oynatici = new Oynatici(simulasyon);
        setBackground(Tema.ARKA);
        setLayout(new BorderLayout(18, 0));
        setBorder(BorderFactory.createEmptyBorder(18, 26, 20, 22));

        JPanel sol = new JPanel(new BorderLayout(0, 6));
        sol.setOpaque(false);
        sol.add(new BaslikPaneli(oynatici.robotSayisi()), BorderLayout.NORTH);
        tahta = new TahtaPaneli(oynatici);
        sol.add(tahta, BorderLayout.CENTER);
        sol.add(new DurumPaneli(oynatici), BorderLayout.SOUTH);
        add(sol, BorderLayout.CENTER);

        YanPanel yan = new YanPanel(oynatici);
        JScrollPane kaydirma = new JScrollPane(yan, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        kaydirma.setBorder(BorderFactory.createEmptyBorder());
        kaydirma.setOpaque(false);
        kaydirma.getViewport().setOpaque(false);
        kaydirma.getVerticalScrollBar().setUnitIncrement(16);
        kaydirma.setPreferredSize(new Dimension(yan.getPreferredSize().width + 18, 400));
        add(kaydirma, BorderLayout.EAST);

        klavye();
    }

    public Oynatici oynatici() { return oynatici; }

    private void klavye() {
        JComponent k = this;
        int mod = JComponent.WHEN_IN_FOCUSED_WINDOW;
        k.getInputMap(mod).put(KeyStroke.getKeyStroke("SPACE"), "oynat");
        k.getInputMap(mod).put(KeyStroke.getKeyStroke("RIGHT"), "ileri");
        k.getInputMap(mod).put(KeyStroke.getKeyStroke("LEFT"), "geri");
        k.getInputMap(mod).put(KeyStroke.getKeyStroke("HOME"), "basa");
        k.getInputMap(mod).put(KeyStroke.getKeyStroke("END"), "sona");
        k.getActionMap().put("oynat", eylem(oynatici::oynatDuraklat));
        k.getActionMap().put("ileri", eylem(oynatici::ileri));
        k.getActionMap().put("geri", eylem(oynatici::geri));
        k.getActionMap().put("basa", eylem(oynatici::basa));
        k.getActionMap().put("sona", eylem(oynatici::sona));
    }

    private AbstractAction eylem(Runnable r) {
        return new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { r.run(); repaint(); }
        };
    }

    /** Pencere açıldığında animasyon zamanlayıcısını başlatır. */
    @Override
    public void addNotify() {
        super.addNotify();
        if (zamanlayici == null) {
            final long[] onceki = {System.nanoTime()};
            zamanlayici = new Timer(16, e -> {
                long simdi = System.nanoTime();
                double ms = (simdi - onceki[0]) / 1_000_000.0;
                onceki[0] = simdi;
                if (oynatici.tik(ms) || oynatici.oynuyor() || tahta.parcacikVar()) {
                    repaint();
                }
            });
            zamanlayici.start();
        }
    }

    @Override
    public void removeNotify() {
        if (zamanlayici != null) {
            zamanlayici.stop();
            zamanlayici = null;
        }
        super.removeNotify();
    }

    /** Ekran dışı çizim için (başsız mod): tüm alt bileşenleri yerleştirir. */
    public static void yerlestir(Container c) {
        c.doLayout();
        for (Component k : c.getComponents()) {
            if (k instanceof Container ct) {
                yerlestir(ct);
            }
        }
    }
}
