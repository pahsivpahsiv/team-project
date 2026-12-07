package ui.components;

import ui.IMenuGrafter;
import ui.MGHelpers;
import ui.layout.UIPartition;
import ui.layout.UIPartitionConstants;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.stream.IntStream;

import static ui.layout.UIPartitionConstants.*;

public class MGPopupDialog implements IMenuGrafter<MGPopupDialog.Params> {
    public static class Params {
        public String titleText;
        public String templateText;
        // Has to be a linked hashmap or the buttons can be reordered arbitrarily
        public LinkedHashMap<String, ActionListener> buttons;
    }

    private JTextField field;
    @Override
    public void graft(JComponent parent, Params params) {
        UIPartition popupPartition = new UIPartition((JPanel)parent, new int[][]{
                {NW.getCode(), N.getCode(), NE.getCode()},
                {CENTER.getCode(), CENTER.getCode(), CENTER.getCode()},
                {S.getCode(), S.getCode(), S.getCode()}
        }, UIPartition.ImageType.Default);
        field = new JTextField(params.templateText);
        popupPartition.map.get(N.getCode()).setLayout(new GridBagLayout());
        popupPartition.map.get(N.getCode()).add(new JLabel(params.titleText));
        popupPartition.map.get(CENTER.getCode()).setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        popupPartition.map.get(CENTER.getCode()).add(field, c);
        MGButtonGroup buttonGroup = new MGButtonGroup();
        buttonGroup.graft(popupPartition.map.get(S.getCode()), MGHelpers.construct(new MGButtonGroup.Params(), x -> {
            x.buttons = params.buttons;
            x.axis = BoxLayout.X_AXIS;
        }));
    }

    public String getInputString() {
        return field.getText();
    }
}
