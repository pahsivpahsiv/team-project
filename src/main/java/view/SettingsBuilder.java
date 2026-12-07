package view;

import interface_adapters.set_username.SetUsernameController;
import interface_adapters.set_username.SetUsernameState;
import interface_adapters.set_username.SetUsernameViewModel;
import interface_adapters.set_username.SetUsernameViewModelListener;
import ui.layout.UIPartition;
import ui.layout.UIPartitionConstants;

import javax.swing.*;
import java.util.Map;

import static ui.layout.UIPartitionConstants.*;

public class SettingsBuilder implements ISceneBuilder, SetUsernameViewModelListener {
    private final SetUsernameViewModel viewModel;
    private final SetUsernameClientController controller;
    private final Runnable onBack;

    private JTextField usernameField;
    private JLabel usernameError;

    public SettingsBuilder(SetUsernameViewModel viewModel, SetUsernameClientController controller, Runnable onBack) {
        this.viewModel = viewModel;
        this.controller = controller;
        this.onBack = onBack;
    }

    @Override
    public void onEnter() { viewModel.addListener(this); }

    @Override
    public void onExit() { viewModel.removeListener(this); }

    private JPanel mainPanel = new JPanel();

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
        usernameField = new JTextField(viewModel.getState().getUsername());
        usernameError = new JLabel(" ");
        usernameField.addActionListener(e -> controller.execute(usernameField.getText())); // on Enter
        settingsPanel.add(usernameField);
        settingsPanel.add(usernameError);

        return this;
    }

    public SettingsBuilder addReturnButton(){
        JButton returnToMenu = new JButton("Return to Menu");

        returnToMenu.addActionListener(x -> onBack.run());
        screenRegions.get(SW.getCode()).add(returnToMenu);

        return this;
    }

    @Override
    public JPanel build() {
        return mainPanel;
    }

    @Override
    public JPanel builderSequence() {
        mainPanel = new JPanel();
        return this
                .addScreenRegions()
                .addSettingsArea()
                .addUsernameSetting()
                .addReturnButton()
                .build();
    }

    @Override
    public void stateChanged() {
        SwingUtilities.invokeLater(() -> {
            SetUsernameState s = viewModel.getState();
            usernameError.setText(s.getUsernameError() == null ? " " : s.getUsernameError());
            if (s.getUsernameError() == null) usernameField.setText(s.getUsername());
        });
    }
}
