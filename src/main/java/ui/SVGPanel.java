package ui;

import com.github.weisj.jsvg.SVGDocument;
import com.github.weisj.jsvg.view.ViewBox;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

// Taken directly from https://github.com/weisJ/jsvg#basic-swing
public class SVGPanel extends JPanel {
    private SVGDocument document;
    public Color color;
    public RenderingHints renderingHints;

    public void setDocument(SVGDocument document) {
        this.document = document;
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
        if(document == null) return;
        renderingHints.keySet().forEach((x) ->
                ((Graphics2D) g).setRenderingHint((RenderingHints.Key)x, renderingHints.get(x)));
        ((Graphics2D) g).setColor(color);

        document.render(this, (Graphics2D) g, new ViewBox(0, 0, getWidth(), getHeight()));
    }
}
