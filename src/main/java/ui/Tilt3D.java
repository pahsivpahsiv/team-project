package ui;

import java.awt.geom.Point2D;
import com.google.zxing.common.PerspectiveTransform;

/**
 * Helper class for math™ for 3D card perspective projection.
 * don't ask me how the math itself works I got it online; see {@code TiltedCard} is this class' primary consumer
 */
public final class Tilt3D {
    public static final double DEFAULT_MAX_TILT = Math.toRadians(12.0);

    // Relative to card size; lower values force perspective more
    public static final double DEFAULT_FOCAL_LENGTH = 2.0;

    private Tilt3D() {
    }

    /**
     * Extra space to avoid clipping around a tilted card.
     */
    public static int tiltMargin(int w, int h) {
        return (int) Math.ceil(Math.max(w, h) * 0.04) + 16;
    }

    /**
     * Mouse position --> tilt angles; adapted from getValues() at
     *https://github.com/micku7zu/vanilla-tilt.js/blob/48f4ee931d4d91dcdd2f91803db67a9f3a16587e/lib/vanilla-tilt.js#L266
     *
     * @param x       mouse position across the card, 0 (left edge) to 1 (right edge)
     * @param y       mouse position down the card, 0 (top edge) to 1 (bottom edge)
     * @param max     the biggest tilt, in radians
     * @param reverse flips which way the card leans
     * @return tiltX, tiltY: the turn around the vertical axis, then around the horizontal one
     */
    public static double[] tiltAngles(double x, double y, double max, boolean reverse) {
        x = Math.min(Math.max(x, 0), 1);
        y = Math.min(Math.max(y, 0), 1);
        int r = reverse ? -1 : 1;

        double tiltX = r * (max - x * max * 2);
        double tiltY = r * (y * max * 2 - max);
        return new double[] {tiltX, tiltY};
    }

    /**
     * Helper math class with immutable values; used to keep per-pixel calculations performant with the sheer quantity
     * of trignonometery!! And linear algebra...
     * Accordingly all values in this object are given as pixels relative to card/screen space.
     */
    public static final class Pose {
        // Rotation matrix that determines where x/y axes end up. The card is flat, so we don't need to care about the
        // z-axis.
        private final double xx, xy, xz;
        private final double yx, yy, yz;
        private final double cameraDistance;

        private final PerspectiveTransform screenToCard;
        private final double width, height;
        private final float[] point = new float[2]; // reused for every pixel, to avoid garbage

        /**
         * @param yaw      input value from tiltAngles, corresponds to left-right
         * @param pitch    input value from tiltAngles, corresponds to up-down
         * @param width    the card's width in pixels
         * @param height   the card's height in pixels
         */
        public Pose(double yaw, double pitch, double width, double height) {
            // see https://en.wikipedia.org/wiki/Rotation_matrix for this math

            // vertical has to come before horizontal (if we wanted to add roll it would go first)
            xx = Math.cos(yaw);
            xy = -Math.sin(yaw) * Math.sin(pitch);
            xz = Math.sin(yaw) * Math.cos(pitch);

            yx = 0;
            yy = Math.cos(pitch);
            yz = Math.sin(pitch);

            // Based on the larger side, so the perspective looks the same at any card size
            cameraDistance = DEFAULT_FOCAL_LENGTH * Math.max(width, height);

            // this mess is used for unproject later
            this.width = width;
            this.height = height;
            Point2D.Double tl = project(-width / 2, -height / 2);
            Point2D.Double tr = project( width / 2, -height / 2);
            Point2D.Double br = project( width / 2,  height / 2);
            Point2D.Double bl = project(-width / 2,  height / 2);
            // ZXing's square goes clockwise from top-left coords ((0,0) -> (1,0) -> (1,1) -> (0,1))
            screenToCard = PerspectiveTransform.quadrilateralToSquare(
                    (float) tl.x, (float) tl.y, (float) tr.x, (float) tr.y,
                    (float) br.x, (float) br.y, (float) bl.x, (float) bl.y);
        }

        /**
         * Card space --> screen space
         */
        public Point2D.Double project(double x, double y) {
            // see https://en.wikipedia.org/wiki/3D_projection
            // we "rotate a point and do a perspective divide"
            double depth = x * xz + y * yz;
            double s = cameraDistance / (cameraDistance - depth);
            return new Point2D.Double((x * xx + y * yx) * s, (x * xy + y * yy) * s);
        }

        /**
         * Screen space --> card space
         *
         * Uses
        *https://github.com/zxing/zxing/blob/master/core/src/main/java/com/google/zxing/common/PerspectiveTransform.java
         * which maps the tilted card's on-screen corners back onto a unit square.
         *
         * @return false if this pixel doesn't line up with the card plane at all
         */
        public boolean unproject(double u, double v, Point2D.Double out) {
            point[0] = (float) u;
            point[1] = (float) v;
            screenToCard.transformPoints(point);
            if (!Float.isFinite(point[0]) || !Float.isFinite(point[1])) return false;

            // ZXing gives 0..1 across the square; turn that back into pixels from the card's centre.
            out.x = (point[0] - 0.5) * width;
            out.y = (point[1] - 0.5) * height;
            return true;
        }
    }
}
