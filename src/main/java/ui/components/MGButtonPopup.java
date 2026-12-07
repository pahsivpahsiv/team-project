package ui.components;

import ui.IMenuGrafter;
import ui.MGHelpers;
import ui.layout.UIPartition;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.LinkedHashMap;

import static ui.layout.UIPartitionConstants.*;

/**
 * A popup with a title, a message and a row of buttons (MGPopupDialog without the text field).
 * Graft it into PopupLayer.content() to show it over the current scene. Buttons don't close the popup on their own;
 * call PopupLayer.close() in their actions.
 */
public class MGButtonPopup implements IMenuGrafter<MGButtonPopup.Params> {
    public static class Params {
        public String titleText;
        public String messageText;
        // Has to be a linked hashmap or the buttons can be reordered arbitrarily
        public LinkedHashMap<String, ActionListener> buttons = new LinkedHashMap<>();
    }

    @Override
    public void graft(JComponent parent, Params params) {
        UIPartition popupPartition = new UIPartition((JPanel) parent, new int[][]{
                {N.getCode(), N.getCode(), N.getCode()},
                {CENTER.getCode(), CENTER.getCode(), CENTER.getCode()},
                {S.getCode(), S.getCode(), S.getCode()}
        }, UIPartition.ImageType.Default);

        JPanel north = popupPartition.map.get(N.getCode());
        north.setLayout(new GridBagLayout());
        JLabel title = new JLabel(params.titleText);
        title.setFont(title.getFont().deriveFont(Font.BOLD));
        north.add(title);

        JPanel center = popupPartition.map.get(CENTER.getCode());
        center.setLayout(new GridBagLayout());
        center.add(new JLabel(params.messageText));

        new MGButtonGroup().graft(popupPartition.map.get(S.getCode()), MGHelpers.construct(new MGButtonGroup.Params(), x -> {
            x.buttons = params.buttons;
            x.axis = BoxLayout.X_AXIS;
        }));
    }
}