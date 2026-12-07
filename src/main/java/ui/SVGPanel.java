package ui;

import com.github.weisj.jsvg.SVGDocument;
import com.github.weisj.jsvg.view.ViewBox;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

// Taken directly from https://github.com/weisJ/jsvg#basic-swing
public class SVGPanel extends JPanel {
    private SVGDocument document;
    public Color color;
    public RenderingHints renderingHints;


    // this is a hacky solution which solves the problem of increasing UI scale for this component
    private BufferedImage cache;
    private double cacheScaleX;
    private double cacheScaleY;

    public void setDocument(SVGDocument document) {
        this.document = document;
        this.cache = null;
    }

    public SVGPanel(SVGDocument document) {
        this.document = document;
        this.color = Color.BLACK;
        this.renderingHints = new RenderingHints(new HashMap<>(Map.of(
                RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON,
                RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE)));
    }

    public SVGPanel(SVGDocument document, LayoutManager2 layout) {
        this.document = document;
        this.color = Color.BLACK;
        this.renderingHints = new RenderingHints(new HashMap<>(Map.of(
                RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON,
                RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE)));
        this.setLayout(layout);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int w = getWidth();
        int h = getHeight();
        if(document == null || w <= 0 || h <= 0) return;

        // this is part of the above hacky solution, would love to know how this actually works given more time!
        AffineTransform tx = ((Graphics2D) g).getTransform();
        double sx = Math.abs(tx.getScaleX());
        double sy = Math.abs(tx.getScaleY());
        int pw = (int) Math.ceil(w * sx);
        int ph = (int) Math.ceil(h * sy);
        if (cache == null || cache.getWidth() != pw || cache.getHeight() != ph
                || cacheScaleX != sx || cacheScaleY != sy) {
            cache = render(pw, ph, sx, sy, w, h);
            cacheScaleX = sx;
            cacheScaleY = sy;
        }
        g.drawImage(cache, 0, 0, w, h, null);
    }
    @NotNull
    private BufferedImage render(int pw, int ph, double sx, double sy, int w, int h) {
        BufferedImage image = new BufferedImage(pw, ph, BufferedImage.TYPE_INT_ARGB_PRE);
        Graphics2D g2 = image.createGraphics();
        g2.scale(sx, sy);
        renderingHints.keySet().forEach((x) -> g2.setRenderingHint((RenderingHints.Key)x, renderingHints.get(x)));
        g2.setColor(color);
        document.render(this, g2, new ViewBox(0, 0, w, h));
        g2.dispose();
        return image;
    }
}
