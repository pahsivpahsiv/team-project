package ui;

import ui.SetPalette;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;

public class StripeBG extends JPanel {
    private static final int STRIPE = 48;      // px, width of one stripe
    private static final double SPEED = 18.0;  // px per second
    private static final int FRAME_MS = 1000 / 30;

    private final SetPalette.BG bg;
    private final boolean animate;
    private final Timer timer = new Timer(FRAME_MS, e -> repaint());
    private final long startNanos = System.nanoTime();

    public StripeBG(SetPalette.BG bg, boolean animate) {
        this.bg = bg;
        this.animate = animate;
        setOpaque(true);
    }

    public static <T extends JComponent> T seeThrough(T root) {
        for (Component child : root.getComponents()) {
            if (child instanceof JScrollPane) continue;
            if (child.getClass() == JPanel.class) ((JPanel) child).setOpaque(false);
            if (child instanceof JComponent component) seeThrough(component);
        }
        return root;
    }

    @Override
    public void addNotify() {
        super.addNotify();
        if (animate) timer.start();
    }

    @Override
    public void removeNotify() {
        timer.stop();
        super.removeNotify();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        int w = getWidth();
        int h = getHeight();
        Color[] colors = SetPalette.stripeColors(bg);

        g2.setColor(colors[0]);
        g2.fillRect(0, 0, w, h);

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(colors[1]);
        double offset = animate ? ((System.nanoTime() - startNanos) / 1e9 * SPEED) % (STRIPE * 2) : 0;

        for (double x = offset - h - STRIPE * 2; x < w; x += STRIPE * 2) {
            Path2D.Double band = new Path2D.Double();
            band.moveTo(x, h);
            band.lineTo(x + STRIPE, h);
            band.lineTo(x + STRIPE + h, 0);
            band.lineTo(x + h, 0);
            band.closePath();
            g2.fill(band);
        }
        g2.dispose();
    }
}