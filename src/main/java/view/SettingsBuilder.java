package view;

import interface_adapters.set_username.*;
import interface_adapters.settings.SettingsController;
import interface_adapters.settings.SettingsState;
import interface_adapters.settings.SettingsViewModel;
import interface_adapters.settings.SettingsViewModelListener;
import ui.MGHelpers;
import ui.SetPalette;
import ui.StripeBG;
import ui.animation.TheForce;
import ui.components.MGButtonPopup;
import ui.layout.PopupLayer;
import ui.layout.UIPartition;
import ui.layout.UIPartitionConstants;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

import static ui.layout.UIPartitionConstants.*;

public class SettingsBuilder implements ISceneBuilder, SetUsernameViewModelListener {
    private final SetUsernameViewModel viewModel;
    private final SetUsernameController controller;
    private final SettingsViewModel settingsViewModel;
    private final SettingsController settingsController;
    private final Consumer<String> onThemeChanged;
    private final Runnable onBack;
    private final SettingsViewModelListener settingsListener = this::settingsChanged;

    private JTextField usernameField;
    private JLabel usernameError;
    private JComboBox<String> themeBox;
    private JCheckBox reduceMotionBox;
    private JCheckBox colorblindBox;
    private JComboBox<String> defaultModeBox;
    private String appliedTheme;
    private PopupLayer openPopup;

    public SettingsBuilder(SetUsernameViewModel viewModel, SetUsernameController controller,
                           SettingsViewModel settingsViewModel, SettingsController settingsController,
                           Consumer<String> onThemeChanged, Runnable onBack) {
        this.viewModel = viewModel;
        this.controller = controller;
        this.settingsViewModel = settingsViewModel;
        this.settingsController = settingsController;
        this.onThemeChanged = onThemeChanged;
        this.onBack = onBack;
    }

    @Override
    public void onEnter() {
        viewModel.addListener(this);
        settingsViewModel.addListener(settingsListener);
    }

    @Override
    public void onExit() {
        viewModel.removeListener(this);
        settingsViewModel.removeListener(settingsListener);
    }

    private JPanel mainPanel = new JPanel();

    @Override
    public JPanel getMainPanel() { return mainPanel; }

    private Map<Integer, JPanel> screenRegions;

    public SettingsBuilder addScreenRegions(){
        var partition = new UIPartition(mainPanel, UIPartitionConstants.get3x3(), UIPartition.ImageType.Default);
        partition.setColumnWeights(new double[]{1, 3, 1});
        partition.setRowWeights(new double[]{1, 3, 1});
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
        JPanel pinnedToTop = new JPanel(new BorderLayout());
        pinnedToTop.add(settingsPanel, BorderLayout.NORTH);
        settingsScrollPane = new JScrollPane(pinnedToTop);
        settingsScrollPane.setPreferredSize(new Dimension(400, 300));
        GridBagConstraints fill = new GridBagConstraints();
        fill.fill = GridBagConstraints.BOTH;
        fill.weightx = 1;
        fill.weighty = 1;
        screenRegions.get(CENTER.getCode()).add(settingsScrollPane, fill);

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

    public SettingsBuilder addThemeSetting(){
        appliedTheme = settingsViewModel.getState().getTheme();
        themeBox = new JComboBox<>(settingsViewModel.getState().getThemeOptions().toArray(String[]::new));
        themeBox.setSelectedItem(appliedTheme);
        themeBox.addActionListener(e -> settingsController.setTheme((String) themeBox.getSelectedItem()));
        settingsPanel.add(themeBox);

        return this;
    }

    public SettingsBuilder addReduceMotionSetting(){
        reduceMotionBox = new JCheckBox("Reduce motion", settingsViewModel.getState().isReduceMotion());
        reduceMotionBox.addActionListener(e -> settingsController.setReduceMotion(reduceMotionBox.isSelected()));
        settingsPanel.add(reduceMotionBox);

        return this;
    }

    public SettingsBuilder addColorblindSetting(){
        colorblindBox = new JCheckBox("Colorblind card colours", settingsViewModel.getState().isColorblind());
        colorblindBox.addActionListener(e -> settingsController.setColorblind(colorblindBox.isSelected()));
        settingsPanel.add(colorblindBox);

        return this;
    }

    public SettingsBuilder addDefaultModeSetting(){
        defaultModeBox = new JComboBox<>(settingsViewModel.getState().getDefaultModeOptions().toArray(String[]::new));
        defaultModeBox.setSelectedItem(settingsViewModel.getState().getDefaultMode());
        defaultModeBox.addActionListener(e ->
                settingsController.setDefaultMode((String) defaultModeBox.getSelectedItem()));
        settingsPanel.add(defaultModeBox);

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
        return StripeBG.seeThrough(mainPanel);
    }

    @Override
    public JPanel builderSequence() {
        mainPanel = new StripeBG(SetPalette.BG.BLUE, !TheForce.reduceMotion);
        return this
                .addScreenRegions()
                .addSettingsArea()
                .addUsernameSetting()
                .addThemeSetting()
                .addReduceMotionSetting()
                .addColorblindSetting()
                .addDefaultModeSetting()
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

    private void settingsChanged() {
        SwingUtilities.invokeLater(() -> {
            SettingsState s = settingsViewModel.getState();
            if (s.getErrorMessage() != null) showError(s.getErrorMessage());

            // string comparisons here hence we do .equals and not ==
            if (!Objects.equals(themeBox.getSelectedItem(), s.getTheme())) themeBox.setSelectedItem(s.getTheme());            reduceMotionBox.setSelected(s.isReduceMotion());
            colorblindBox.setSelected(s.isColorblind());
            if (!Objects.equals(defaultModeBox.getSelectedItem(), s.getDefaultMode())) {
                defaultModeBox.setSelectedItem(s.getDefaultMode());
            }

            if (!Objects.equals(s.getTheme(), appliedTheme)) {
                appliedTheme = s.getTheme();
                onThemeChanged.accept(appliedTheme);
            }
        });
    }

    private void showError(String message) {
        closePopup();
        openPopup = PopupLayer.open(mainPanel);
        new MGButtonPopup().graft(openPopup.content(), MGHelpers.construct(new MGButtonPopup.Params(), p -> {
            p.titleText = "Something went wrong";
            p.messageText = message;
            p.buttons = new LinkedHashMap<>();
            p.buttons.put("OK", MGHelpers.asAction(this::closePopup));
        }));
    }

    private void closePopup() {
        if (openPopup != null) {
            openPopup.close();
            openPopup = null;
        }
    }
}
