package ui.animation;

import ui.Tilt3D;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.Arrays;

/**
 * Holds a levitated component and draws it tilted by the mouse, nudged a little, with a shadow.
 *
 * The component is a real child, so it still gets mouse events, but we don't let Swing paint it
 * directly. Instead we take a snapshot of it and draw that snapshot through {@link Tilt3D.Pose}.
 *
 * This is a bit bigger than the component (by {@link #margin} on each side) so there's room to
 * draw the tilted edges and the shadow.
 */
final class TiltedCard extends JComponent {
    // px; determines how far the card moves towards the mouse at max lift */
    private static final double NUDGE = 3;
    // px; determines how far the shadow can go away from the mouse at max lift*/
    private static final double SHADOW_PARALLAX = 5;
    // px; determines how far the shadow goes below the card at max lift
    private static final double SHADOW_DROP = 8;
    // 0-255; determines how dark the shadow is at max lift
    private static final int SHADOW_ALPHA = 55;

    final JComponent content;
    final int margin;

    private double nx, ny;
    private double maxTilt = Tilt3D.DEFAULT_MAX_TILT;

    // 0-1; normalized value that determines how far up the card is, visually
    private double lift;

    private BufferedImage snapshot;
    private BufferedImage tilted;

    TiltedCard(JComponent content, int margin) {
        this.content = content;
        this.margin = margin;
        setLayout(null);
        setOpaque(false);
        add(content);
    }

    /**
     * @param nx mouse position across the card, -1 (left edge) to 1 (right edge)
     * @param ny mouse position down the card, -1 (top edge) to 1 (bottom edge)
     */
    void setPointer(double nx, double ny, double maxTilt) {
        this.nx = clamp(nx, -1, 1);
        this.ny = clamp(ny, -1, 1);
        this.maxTilt = maxTilt;
        repaint();
    }

    double getPointerX() {
        return nx;
    }

    double getPointerY() {
        return ny;
    }

    double getMaxTilt() {
        return maxTilt;
    }

    void setLift(double lift) {
        this.lift = clamp(lift, 0, 1);
        repaint();
    }

    double getLift() {
        return lift;
    }

    @Override
    public void doLayout() {
        content.setBounds(margin, margin,
                Math.max(1, getWidth() - 2 * margin),
                Math.max(1, getHeight() - 2 * margin));
    }

    /**
     * We do this comparison ourselves to stop other cards from being levitated while you're levitating this one
     */
    @Override
    public boolean contains(int x, int y) {
        return content.getBounds().contains(x, y);
    }

    /**
     * Necessary to stop children from painting themselves, silly children
     */
    @Override
    protected boolean isPaintingOrigin() {
        return true;
    }

    @Override
    protected void paintChildren(Graphics g) {
        int w = content.getWidth();
        int h = content.getHeight();
        if (w <= 0 || h <= 0 || getWidth() <= 0 || getHeight() <= 0) return;

        // We use this to keep things performant when doing ops for every pixel in the card
        double[] tilt = Tilt3D.tiltAngles((nx + 1) / 2, (ny + 1) / 2, maxTilt, true);
        Tilt3D.Pose pose = new Tilt3D.Pose(-tilt[0], tilt[1], w, h);
        double centerX = margin + w / 2.0 + nx * NUDGE;
        double centerY = margin + h / 2.0 + ny * NUDGE;

        takeSnapshot(w, h);
        drawTilted(pose, centerX, centerY);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        // At lift 0 the shadow sits exactly under the card (hidden) and is fully transparent.
        g2.setColor(new Color(0, 0, 0, (int) Math.round(SHADOW_ALPHA * lift)));
        g2.fill(outline(pose, w, h,
                centerX - nx * SHADOW_PARALLAX * lift,
                centerY + (SHADOW_DROP - ny * SHADOW_PARALLAX) * lift));
        g2.drawImage(tilted, 0, 0, null);
        g2.dispose();
    }

    /**
     * Renders the content, flat, into {@link #snapshot}.
     */
    private void takeSnapshot(int w, int h) {
        if (snapshot == null || snapshot.getWidth() != w || snapshot.getHeight() != h) {
            snapshot = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB_PRE);
        }
        Graphics2D g = snapshot.createGraphics();
        g.setComposite(AlphaComposite.Clear);
        g.fillRect(0, 0, w, h);
        g.setComposite(AlphaComposite.SrcOver);
        // we're already doing a paint so this is the way around running into ordering issues
        content.printAll(g);
        g.dispose();
    }

    /**
     * Fills {@link #tilted} with the snapshot as seen through {@code pose}.
     *
     * Adapted: https://sources.debian.org/src/libjhlabs-filters-java/2.0.235-4/com/jhlabs/image/TransformFilter.java
     */
    private void drawTilted(Tilt3D.Pose pose, double centerX, double centerY) {
        int w = snapshot.getWidth();
        int h = snapshot.getHeight();
        if (tilted == null || tilted.getWidth() != getWidth() || tilted.getHeight() != getHeight()) {
            tilted = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_ARGB_PRE);
        }

        int[] src = pixels(snapshot);
        int[] dst = pixels(tilted);
        Arrays.fill(dst, 0);

        Rectangle area = outline(pose, w, h, centerX, centerY).getBounds()
                .intersection(new Rectangle(0, 0, getWidth(), getHeight()));

        Point2D.Double onCard = new Point2D.Double();
        for (int py = area.y; py < area.y + area.height; py++) {
            for (int px = area.x; px < area.x + area.width; px++) {
                // changed to work for center coords
                if (!pose.unproject(px + 0.5 - centerX, py + 0.5 - centerY, onCard)) continue;
                dst[py * getWidth() + px] = sample(src, w, h, onCard.x + w / 2.0, onCard.y + h / 2.0);
            }
        }
    }

    /** The four corners of the tilted card, as a shape on screen. */
    private static Path2D outline(Tilt3D.Pose pose, int w, int h, double centerX, double centerY) {
        double hw = w / 2.0, hh = h / 2.0;
        double[][] corners = {{-hw, -hh}, {hw, -hh}, {hw, hh}, {-hw, hh}};

        Path2D.Double path = new Path2D.Double();
        for (double[] corner : corners) {
            Point2D.Double p = pose.project(corner[0], corner[1]);
            if (path.getCurrentPoint() == null) path.moveTo(centerX + p.x, centerY + p.y);
            else path.lineTo(centerX + p.x, centerY + p.y);
        }
        path.closePath();
        return path;
    }

    /**
     * Bilinear sample for drawTilted oh god math math math math aaaaaaaaa (it's fine it's basically shader code)
     */
    private static int sample(int[] src, int w, int h, double x, double y) {
        // see https://en.wikipedia.org/wiki/Bilinear_interpolation
        x -= 0.5; // pixel centres again
        y -= 0.5;
        if (x < -1 || y < -1 || x > w || y > h) return 0;

        int x0 = (int) Math.floor(x);
        int y0 = (int) Math.floor(y);
        float fx = (float) (x - x0);
        float fy = (float) (y - y0);

        int topLeft = pixelAt(src, w, h, x0, y0);
        int topRight = pixelAt(src, w, h, x0 + 1, y0);
        int bottomLeft = pixelAt(src, w, h, x0, y0 + 1);
        int bottomRight = pixelAt(src, w, h, x0 + 1, y0 + 1);

        int result = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            float top = TheForce.lerp(channel(topLeft, shift), channel(topRight, shift), fx);
            float bottom = TheForce.lerp(channel(bottomLeft, shift), channel(bottomRight, shift), fx);
            result |= Math.round(TheForce.lerp(top, bottom, fy)) << shift;
        }
        return result;
    }

    private static int pixelAt(int[] src, int w, int h, int x, int y) {
        if (x < 0 || y < 0 || x >= w || y >= h) return 0;
        return src[y * w + x];
    }

    private static int channel(int argb, int shift) {
        return (argb >>> shift) & 0xFF;
    }

    /**
     * The image's own pixel array, so we can read/write it without copying.
     */
    private static int[] pixels(BufferedImage image) {
        return ((DataBufferInt) image.getRaster().getDataBuffer()).getData();
    }

    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }
}
