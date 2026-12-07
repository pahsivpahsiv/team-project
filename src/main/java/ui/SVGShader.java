package ui;

import com.github.weisj.jsvg.paint.SimplePaintSVGPaint;
import com.github.weisj.jsvg.parser.DomElement;
import com.github.weisj.jsvg.parser.DomProcessor;

import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * A shader class adapted from https://github.com/weisJ/jsvg#dom-manipulation.
 * It is responsible for painting and shading SVGs, used primarily by ImageService.
 */
public class SVGShader {
    /**
     * Exposed implementation of pain for the sake of flexibility
     */
    public static class DynamicPaint implements SimplePaintSVGPaint {
        private Paint paint;

        public DynamicPaint(Paint initialPaint) {
            this.paint = initialPaint;
        }

        public void setPaint(Paint paint) {
            this.paint = paint;
        }

        // TODO: make this shade them like actual set icons, with hatching and such
        public void setShade(Color baseColor, float factor) {
            int r = Math.min(255, Math.max(0, Math.round(baseColor.getRed() * factor)));
            int g = Math.min(255, Math.max(0, Math.round(baseColor.getGreen() * factor)));
            int b = Math.min(255, Math.max(0, Math.round(baseColor.getBlue() * factor)));
            this.paint = new Color(r, g, b, baseColor.getAlpha());
        }

        @Override
        public Paint paint() {
            return paint;
        }
    }

    /**
     * Processor implementation that binds DynamicPaint to specific SVG element IDs.
     * TODO: This class is a mess and I have no idea how this works, send help, I am on the ground, shaking in fear, knees weak, arms heavy
     */
    public static class ColorOverrideProcessor implements DomProcessor {
        private final Map<String, DynamicPaint> overrides = new HashMap<>();
        private final DynamicPaint fillPaint;
        private final DynamicPaint strokePaint;

        public ColorOverrideProcessor(DynamicPaint fillPaint, DynamicPaint strokePaint) {
            this.fillPaint = fillPaint;
            this.strokePaint = strokePaint;
        }

//        @Override
//        public void process(DomElement root) {
//            String tag = root.tagName();
//            if (Set.of("polygon", "path", "rect", "circle", "ellipse").contains(tag)) {
//                String fillUid = UUID.randomUUID().toString();
//                String strokeUid = UUID.randomUUID().toString();
//
//                root.document().registerNamedElement(fillUid, fillPaint);
//                root.document().registerNamedElement(strokeUid, strokePaint);
//
//                // I have no idea don't ask me
//                root.setAttribute("fill", "url(#" + fillUid + ")");
//
//                if (root.attribute("stroke") != null && !"none".equals(root.attribute("stroke"))) {
//                    root.setAttribute("stroke", "url(#" + strokeUid + ")");
//                }
//            }
//            root.children().forEach(this::process);
//        }
        /** Dunno if this works properly */
        @Override
        public void process(DomElement root) {
            String tag = root.tagName();

            if (Set.of("polygon", "path", "rect", "circle", "ellipse").contains(tag)) {
                String fill = root.attribute("fill");

                // Preserve transparent and pattern fills
                if (fill != null
                        && !"none".equals(fill)
                        && !fill.startsWith("url(#")) {

                    String fillUid = UUID.randomUUID().toString();
                    root.document().registerNamedElement(fillUid, fillPaint);
                    root.setAttribute("fill", "url(#" + fillUid + ")");
                }

                if (root.attribute("stroke") != null
                        && !"none".equals(root.attribute("stroke"))) {

                    String strokeUid = UUID.randomUUID().toString();
                    root.document().registerNamedElement(strokeUid, strokePaint);
                    root.setAttribute("stroke", "url(#" + strokeUid + ")");
                }
            }

            root.children().forEach(this::process);
        }
    }
}
