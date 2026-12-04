package ui.animation;

import ui.Tilt3D;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Helper class that levitates components onto a layered pane for tween/tilt operations
 */
final class Levitation {
    /**
     * Tracks all active levitations; WeakHashMap allows objects to be picked up by GC
     */
    private static final Map<JComponent, Levitation> levitated = new WeakHashMap<>();

    final JLayeredPane layeredPane;
    final JComponent target;
    final JComponent ghost;
    final TiltedCard card;

    // layered pane coordinate-space
    final Rectangle restingBounds;

    Tween moveTween;
    Tween tiltTween;

    private Levitation(JLayeredPane layeredPane, JComponent target, JComponent ghost,
                       TiltedCard card, Rectangle restingBounds) {
        this.layeredPane = layeredPane;
        this.target = target;
        this.ghost = ghost;
        this.card = card;
        this.restingBounds = restingBounds;
    }

    static Levitation find(JComponent target) {
        return levitated.get(target);
    }

    static Levitation findOrLevitate(JComponent target) {
        Levitation lev = find(target);
        return lev != null ? lev : levitate(target);
    }

    /**
     * Lifts {@code target} into a {@link TiltedCard} on the layered pane and puts a ghost in its old spot.
     * @param target The target to lift onto the layered pane
     * @return A Levitation object to track the ghosty
     */
    static Levitation levitate(JComponent target) {
        JLayeredPane layeredPane = SwingUtilities.getRootPane(target).getLayeredPane();
        Rectangle restingBounds = SwingUtilities.convertRectangle(
                target.getParent(), target.getBounds(), layeredPane);
        int margin = Tilt3D.tiltMargin(restingBounds.width, restingBounds.height);

        JComponent ghost = createGhost(target);
        swap(target, ghost);

        TiltedCard card = new TiltedCard(target, margin);
        card.setBounds(grow(restingBounds, margin));
        layoutTree(card);

        layeredPane.add(card, JLayeredPane.DRAG_LAYER);
        layeredPane.repaint(card.getBounds());

        Levitation lev = new Levitation(layeredPane, target, ghost, card, restingBounds);
        levitated.put(target, lev);
        return lev;
    }

    /**
     * Scales the {@link TiltedCard} from rest s.t. it appears {@code scalar} times its normal size (centered on its
     * usual coords)
     * @param scalar The scale to up the bounds by
     */
    Rectangle cardBoundsAtScale(float scalar) {
        int w = Math.round(restingBounds.width * scalar);
        int h = Math.round(restingBounds.height * scalar);
        Rectangle scaled = new Rectangle(
                restingBounds.x + (restingBounds.width - w) / 2,
                restingBounds.y + (restingBounds.height - h) / 2, w, h);
        return grow(scaled, card.margin);
    }

    /**
     * Replaces the ghost with the tilted card (returning it to its normal layout position).
     */
    void putBack() {
        levitated.remove(target);
        if (tiltTween != null) tiltTween.stop();

        Rectangle cardBounds = card.getBounds();
        Rectangle slot = ghost.getBounds();

        layeredPane.remove(card);
        card.remove(target);
        swap(ghost, target);
        target.setBounds(slot);
        layoutTree(target);

        layeredPane.repaint(cardBounds);
    }

    /**
     * Lays out a component and everything inside it. Swing would normally do this later, but during an animation we
     * paint every frame and can't wait.
     * @param component The component whose layoutTree we get; takes recursive inputs
     */
    static void layoutTree(Component component) {
        if (component instanceof Container container) {
            container.doLayout();
            for (Component child : container.getComponents()) {
                layoutTree(child);
            }
        }
    }

    /**
     * Swaps one component for another, keeping its GridBagConstraints and position among its siblings.
     * @param out The one to swap out
     * @param in The replacement component
     */
    private static void swap(Component out, Component in) {
        Container parent = out.getParent();
        Object constraints = null;

        // Could add support for other layouts
        if (parent.getLayout() instanceof GridBagLayout gridBag) {
            constraints = gridBag.getConstraints(out);
        }
        int index = Arrays.asList(parent.getComponents()).indexOf(out);

        parent.remove(out);
        parent.add(in, constraints, index);
        parent.revalidate();
        parent.repaint();
    }

    /**
     * Creates a ghost
     * @param target
     * @return
     */
    private static JComponent createGhost(JComponent target) {
        JPanel ghost = new JPanel();
        ghost.setOpaque(false);
        ghost.setPreferredSize(target.getPreferredSize());
        ghost.setMinimumSize(target.getMinimumSize());
        ghost.setBounds(target.getBounds());
        return ghost;
    }

    private static Rectangle grow(Rectangle r, int margin) {
        Rectangle grown = new Rectangle(r);
        grown.grow(margin, margin);
        return grown;
    }
}
