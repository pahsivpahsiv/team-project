package ui.components;

import app.ImageService;
import ui.IMenuGrafter;
import ui.SVGPanel;
import ui.SetPalette;
import ui.Tilt3D;
import ui.animation.TheForce;
import ui.layout.UIPartition;
import ui.layout.UIPartitionConstants;

import static javax.swing.text.StyleConstants.getBackground;
import static ui.layout.UIPartitionConstants.*;

import javax.swing.*;
import javax.swing.border.BevelBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseAdapter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.EventListener;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

public class MGSetCard implements IMenuGrafter<MGSetCard.Params> {
    public static class Params {
        public int[] setParameters;
        public Consumer<Point> onMouseEnter;
        public Consumer<Point> onMouseExit;
        public Consumer<Point> onClick;
        public boolean colorblind;
    }

    @Override
    public void graft(JComponent parent, Params params) {
        GridBagLayout layout = new GridBagLayout();
        GridBagConstraints constraints = new GridBagConstraints();
        parent.setLayout(layout);

        constraints.weightx = 1;
        constraints.weighty = 1;
        constraints.anchor = GridBagConstraints.CENTER;
        constraints.fill = GridBagConstraints.BOTH;

        constraints.gridx = 1;
        constraints.gridy = 1;

        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int arc = Math.max(8, Math.min(getWidth(), getHeight()) / 6);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
                g2.setColor(SetPalette.CARD_EDGE);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, arc, arc);
                g2.dispose();
            }
        };

        card.setBackground(SetPalette.cardFace(false));
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        setupListeners(parent, card, params);

        UIPartition cardPartition = new UIPartition(card, get3x3(), UIPartition.ImageType.SVG);
        cardPartition.map.values().forEach(cell -> cell.setOpaque(false));

        cardPartition.setColumnWeights(new double[]{1, 5, 1});

        // TODO: make this better and/or use a helper
        int[] componentSegments = switch(params.setParameters[1]){
            case 1 -> new int[] {CENTER.getCode()};
            case 2 -> new int[] {N.getCode(), S.getCode()};
            case 3 -> new int[] {N.getCode(), CENTER.getCode(), S.getCode()};
            default -> throw new IllegalStateException("Unexpected value of param 1: " + params.setParameters[1]);
        };

        Color col = SetPalette.shapeColor(params.setParameters[2], params.colorblind);

        for (int i : componentSegments) {
            ((SVGPanel)cardPartition.map.get(i)).setDocument( // TODO: avoid this cast
                    ImageService.getCardImage(params.setParameters[0], params.setParameters[3], col, col) // TODO: input the actual image and color
            );
        }

        // also adds a little color label
        if (params.colorblind) {
            JLabel tag = new JLabel(SetPalette.colorLetter(params.setParameters[2]));
            tag.setForeground(col);
            tag.setFont(tag.getFont().deriveFont(Font.BOLD));
            cardPartition.map.get(NW.getCode()).add(tag);
        }

        // TODO: remove this, it does nothing
//        ((SVGPanel)cardPartition.map.get(CENTER.getCode())).color = Color.RED;
//        ((SVGPanel)cardPartition.map.get(CENTER.getCode())).renderingHints =
//                new RenderingHints(new HashMap<>(Map.of(
//                RenderingHints.KEY_ANTIALIASING,
//                RenderingHints.VALUE_ANTIALIAS_ON,
//                RenderingHints.KEY_STROKE_CONTROL,
//                RenderingHints.VALUE_STROKE_DEFAULT,
//                RenderingHints.KEY_DITHERING,
//                RenderingHints.VALUE_DITHER_ENABLE)));
        cardPartition.map.get(CENTER.getCode()).revalidate();
        cardPartition.map.get(CENTER.getCode()).repaint();

        parent.add(card, constraints);
    }

    private void setupListeners(JComponent target, JPanel card, Params p) {
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (p.onClick != null) p.onClick.accept(e.getPoint());
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                if (p.onMouseEnter != null) p.onMouseEnter.accept(e.getPoint());
                updateTilt(target, card, e.getPoint());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (p.onMouseExit != null) p.onMouseExit.accept(e.getPoint());
                TheForce.easeTiltTo(target, 0, 0, 0.2f); // settle back to flat
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                updateTilt(target, card, e.getPoint());
            }
        };
        card.addMouseListener(mouse);
        card.addMouseMotionListener(mouse);
    }

    /**
     * The whole cell floats and tilts (not just the card inside it), so the mouse position has to be relative to it
     */
    private void updateTilt(JComponent target, JPanel card, Point point) {
        if (TheForce.reduceMotion) return;
        Point cellPoint = SwingUtilities.convertPoint(card, point, target);
        TheForce.tiltTo(target, cellPoint, Tilt3D.DEFAULT_MAX_TILT);
    }
}
