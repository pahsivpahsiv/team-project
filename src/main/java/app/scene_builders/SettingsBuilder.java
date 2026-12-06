package app.scene_builders;

import ui.layout.UIPartition;
import ui.layout.UIPartitionConstants;

import javax.swing.*;
import java.util.Map;

import static ui.layout.UIPartitionConstants.*;

public class SettingsBuilder implements ISceneBuilder {
    private final AppBuilder parent;
    @Override
    public IAppBuilder getParent() { return parent; }

    public SettingsBuilder(AppBuilder parent) {
        this.parent = parent;
    }

    private final JPanel mainPanel = new JPanel();

    @Override
    public JPanel getMainPanel() { return mainPanel; }

    private Map<Integer, JPanel> screenRegions;

    public SettingsBuilder addScreenRegions(){
        var partition = new UIPartition(mainPanel, UIPartitionConstants.get3x3(), UIPartition.ImageType.Default);
        screenRegions = partition.map;

        // Debug to display screen regions
//        for (int i : screenRegions.keySet()){
//            screenRegions.get(i).setBorder(BorderFactory.createDashedBorder(new RadialGradientPaint(0, 0, 1, new float[] { 0, 1 }, new Color[]{ Color.GRAY, Color.GRAY })));
//        }

        return this;
    }

    private JScrollPane settingsScrollPane;
    private JPanel settingsPanel;
    public SettingsBuilder addSettingsArea(){
        settingsPanel = new JPanel();
        settingsPanel.setLayout(new BoxLayout(settingsPanel, BoxLayout.Y_AXIS));
        settingsScrollPane = new JScrollPane(settingsPanel);
        screenRegions.get(CENTER.getCode()).add(settingsScrollPane);

        return this;
    }

    public SettingsBuilder addUsernameSetting(){
        var textField = new JTextField("Username");
        settingsPanel.add(textField);
        // TODO: IMPLEMENTATION TASK - plug in username use case!

        return this;
    }

    public SettingsBuilder addReturnButton(){
        JButton returnToMenu = new JButton("Return to Menu");

        returnToMenu.addActionListener(x -> {
            MenuBuilder menuBuilder = new MenuBuilder(parent);
            SceneLoader.EnterScene(menuBuilder);
        });
        screenRegions.get(SW.getCode()).add(returnToMenu);

        return this;
    }

    @Override
    public JPanel build() {
        return mainPanel;
    }

    @Override
    public JPanel builderSequence() {
        return this
                .addScreenRegions()
                .addSettingsArea()
                .addUsernameSetting()
                .addReturnButton()
                .build();
    }
}
