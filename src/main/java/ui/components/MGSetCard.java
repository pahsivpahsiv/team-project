package ui.components;

import app.ImageService;
import ui.IMenuGrafter;
import ui.SVGPanel;
import ui.layout.UIPartition;
import ui.layout.UIPartitionConstants;

import static ui.layout.UIPartitionConstants.*;

import javax.swing.*;
import javax.swing.border.BevelBorder;
import java.awt.*;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class MGSetCard implements IMenuGrafter<MGSetCard.Params> {
    public static class Params {
        public int[] setParameters;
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

        JPanel card = new JPanel();
        card.setBorder(new BevelBorder(BevelBorder.LOWERED, Color.GRAY, Color.WHITE));

        UIPartition cardPartition = new UIPartition(card, UIPartitionConstants.get3x3(), UIPartition.ImageType.SVG);
        ((SVGPanel)cardPartition.map.get(CENTER.getCode())).setDocument( // TODO: avoid this cast
            ImageService.getCardImage(3, Color.red, Color.red) // TODO: input the actual image and color
        );
        ((SVGPanel)cardPartition.map.get(CENTER.getCode())).color = Color.RED;
        ((SVGPanel)cardPartition.map.get(CENTER.getCode())).renderingHints =
                new RenderingHints(new HashMap<>(Map.of(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON,
                RenderingHints.KEY_STROKE_CONTROL,
                RenderingHints.VALUE_STROKE_DEFAULT,
                        RenderingHints.KEY_DITHERING,
                        RenderingHints.VALUE_DITHER_ENABLE)));
        cardPartition.map.get(CENTER.getCode()).revalidate();
        cardPartition.map.get(CENTER.getCode()).repaint();

        parent.add(card, constraints);
    }
}
