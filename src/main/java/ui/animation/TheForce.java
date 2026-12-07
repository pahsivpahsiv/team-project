package ui.animation;

import javax.swing.*;
import java.awt.*;

/**
 * The Force is capable of lifting a JComponent onto a JLayeredPane losslessly by leaving a panel in its place.
 * Then numerous operations can be performed using the Force.
 *
 * This class is the part the rest of the UI talks to: it sets up the tweens that move, scale and
 * tilt things. The lifting itself is done by {@link Levitation}, and the tilted drawing (with its
 * nudge and shadow) by {@link TiltedCard}.
 */
public class TheForce {
    public static boolean reduceMotion = false;

    /**
     * Moves a levitated component so its top-left lands on {@code end}.
     */
    public static Tween moveToPos(JComponent component, Point end, Runnable callback, float duration) {
        Levitation lev = Levitation.findOrLevitate(component);
        Rectangle start = lev.card.getBounds();
        int margin = lev.card.margin;
        Rectangle finish = new Rectangle(end.x - margin, end.y - margin, start.width, start.height);

        // Sliding around doesn't change how high the card is, so the lift stays where it is.
        return animateBounds(lev, finish, lev.card.getLift(), TweenEase.easeInOutBack, callback, duration);
    }
    public static Tween moveToPos(JComponent component, Point end, float duration) {
        return moveToPos(component, end, null, duration);
    }

    /**
     * Scales a component around its resting centre. The component is levitated on the first call and
     * put back into its layout once it's scaled back down to {@code scalar == 1}.
     */
    public static Tween moveToScale(JComponent component, float scalar, float duration) {
        if (Levitation.find(component) == null && scalar == 1f) return null; // already resting
        Levitation lev = Levitation.findOrLevitate(component);

        Runnable whenDone = scalar == 1f ? lev::putBack : null;
        // Growing means lifting off the table; shrinking back to normal size means landing.
        double liftTo = scalar > 1f ? 1 : 0;
        return animateBounds(lev, lev.cardBoundsAtScale(scalar), liftTo,
                TweenEase.easeInOutQuad, whenDone, duration);
    }

    /**
     * Combined move & scale method; check their implementations for notes
     * @param component
     * @param end
     * @param scalar
     * @param callback
     * @param duration
     * @return
     */
    public static Tween moveToPosAndScale(JComponent component, Point end, float scalar, Runnable callback, float duration) {
        Levitation lev = Levitation.findOrLevitate(component);
        Rectangle sized = lev.cardBoundsAtScale(scalar);
        int margin = lev.card.margin;
        Rectangle finish = new Rectangle(end.x - margin, end.y - margin, sized.width, sized.height);
        double liftTo = scalar > 1f ? 1 : 0;
        return animateBounds(lev, finish, liftTo, TweenEase.easeInOutBack, callback, duration);
    }

    /**
     * A centered combined move & scale method
     * @param component
     * @param center
     * @param scalar
     * @param callback
     * @param duration
     * @return
     */
    public static Tween moveCenterToAndScale(JComponent component, Point center, float scalar, Runnable callback, float duration) {
        Levitation lev = Levitation.findOrLevitate(component);
        Rectangle sized = lev.cardBoundsAtScale(scalar);
        Rectangle finish = new Rectangle(
                center.x - sized.width / 2,
                center.y - sized.height / 2,
                sized.width, sized.height);
        double liftTo = scalar > 1f ? 1 : 0;
        return animateBounds(lev, finish, liftTo, TweenEase.easeInOutBack, callback, duration);
    }

    /**
     * Tilts a levitated component towards a mouse position (given in the component's own coordinates).
     */
    public static void tiltTo(JComponent target, Point mouse, double maxTilt) {
        if (reduceMotion) return;
        Levitation lev = Levitation.find(target);
        if (lev == null) return;

        // The mouse moving wins over an "ease back to flat" that's still running.
        if (lev.tiltTween != null) {
            lev.tiltTween.stop();
            lev.tiltTween = null;
        }

        double halfW = Math.max(1.0, target.getWidth() / 2.0);
        double halfH = Math.max(1.0, target.getHeight() / 2.0);
        lev.card.setPointer((mouse.x - halfW) / halfW, (mouse.y - halfH) / halfH, maxTilt);
    }

    /**
     * Eases the tilt towards a pointer position, -1 to 1 on each axis. {@code (0, 0)} lays the card flat.
     */
    public static Tween easeTiltTo(JComponent target, double nx, double ny, float duration) {
        Levitation lev = Levitation.find(target);
        if (lev == null) return null;
        if (lev.tiltTween != null) lev.tiltTween.stop();

        TiltedCard card = lev.card;
        double startX = card.getPointerX();
        double startY = card.getPointerY();

        Tween t = new Tween(duration, x -> card.setPointer(
                startX + (nx - startX) * x,
                startY + (ny - startY) * x,
                card.getMaxTilt()), TweenEase.easeOutQuad);

        lev.tiltTween = t;
        t.start();
        return t;
    }

    /**
     * Tweens the card's bounds and lift together, cancelling whatever move/scale was already
     * running. Both start from wherever they currently are, so interrupting a hover halfway
     * doesn't make anything jump.
     */
    private static Tween animateBounds(Levitation lev, Rectangle to, double liftTo,
                                       TweenEase ease, Runnable whenDone, float duration) {
        if (lev.moveTween != null) lev.moveTween.stop();
        Rectangle from = lev.card.getBounds();
        double liftFrom = lev.card.getLift();

        Tween t = new Tween(duration, x -> {
            Rectangle old = lev.card.getBounds();
            lev.card.setBounds(lerpRect(from, to, x));
            lev.card.setLift(liftFrom + (liftTo - liftFrom) * x);
            Levitation.layoutTree(lev.card);
            lev.layeredPane.repaint(old.union(lev.card.getBounds()));
        }, whenDone, ease);

        lev.moveTween = t;
        t.start();
        return t;
    }

    private static Rectangle lerpRect(Rectangle a, Rectangle b, float t) {
        return new Rectangle(
                Math.round(lerp(a.x, b.x, t)),
                Math.round(lerp(a.y, b.y, t)),
                Math.round(lerp(a.width, b.width, t)),
                Math.round(lerp(a.height, b.height, t)));
    }

    // package-private
    static float lerp(float a, float b, float t) {
        return a * (1 - t) + b * t;
    }

    static float inverseLerp(float a, float b, float t) {
        return (t - a) / (b - a);
    }
}
