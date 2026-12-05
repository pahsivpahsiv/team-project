package app.scene_builders;

import org.jetbrains.annotations.NotNull;
import ui.MGHelpers;
import ui.components.MGButtonGroup;
import ui.components.MGPopupDialog;
import ui.layout.UIPartition;
import ui.layout.UIPartitionConstants;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Scene Builder for the main menu that populates buttons and settings.
 */
public class MenuBuilder implements ISceneBuilder {
    private final AppBuilder parent;
    @Override
    public IAppBuilder getParent() { return parent; }

    public MenuBuilder(AppBuilder parent) {
        this.parent = parent;
    }

    private final JPanel mainPanel = new JPanel();

    @Override
    public JPanel getMainPanel() { return mainPanel; }

    private Map<Integer, JPanel> screenRegions;

    public MenuBuilder addScreenRegions(){
        var partition = new UIPartition(mainPanel, new int[][]{ // TODO: replace magic numbers
                {0, 1, 1, 2},
                {3, 4, 4, 4},
                {5, 5, 5, 5},
        }, UIPartition.ImageType.Default);
        screenRegions = partition.map;

        // Debug for loop that allows us to display borders
//        for (int i : screenRegions.keySet()){
//            screenRegions.get(i).setBorder(BorderFactory.createDashedBorder(new RadialGradientPaint(0, 0, 1, new float[] { 0, 1 }, new Color[]{ Color.GRAY, Color.GRAY })));
//        }

        return this;
    }

    public MenuBuilder addTitle(){
        var title = new JLabel("SET");
        screenRegions.get(1).add(title);

        return this;
    }

    /**
     * Adds the basic menu control flow buttons (including start/exit game)
     * @return
     */
    public MenuBuilder addControlFlow(){
        MGButtonGroup buttonGroup = new MGButtonGroup();
        screenRegions.get(3).setLayout(new FlowLayout(FlowLayout.LEFT)); // TODO: Replace "3" with a static final var
        buttonGroup.graft(screenRegions.get(3), MGHelpers.construct(new MGButtonGroup.Params(), p ->
        {
            // TODO: ensure these have a consistent order, for some reason it's random!
            p.buttons = new HashMap<>(Map.of(
                    "Create Lobby", MGHelpers.asAction(parent::createLobby),
                    "Join Lobby", MGHelpers.asAction(this::joinLobbyPopup),
                    "Exit", MGHelpers.asAction(parent::exitGame),
                    "Settings", MGHelpers.asAction(() -> {
                        SettingsBuilder settingsBuilder = new SettingsBuilder(parent);
                        SceneLoader.EnterScene(settingsBuilder);
                    }) // TODO: add settings
            ));

            p.axis = BoxLayout.Y_AXIS;
        }));

        return this;
    }

    /**
     * Creates a lobby popup where you can enter a code
     */
    private void joinLobbyPopup(){
        JLayeredPane layeredPane = SwingUtilities.getRootPane(mainPanel).getLayeredPane();
        JPanel layerPanel = getLayerPanel(layeredPane); // IntelliJ suggested splitting this so I did

        UIPartition layerPartition = new UIPartition(layerPanel, UIPartitionConstants.get3x3(), UIPartition.ImageType.Default);
        layerPartition.map.values().forEach(cell -> cell.setOpaque(false));
        var center = layerPartition.map.get(UIPartitionConstants.CENTER.getCode());
        MGPopupDialog popupDialog = new MGPopupDialog();
        popupDialog.graft(center, MGHelpers.construct(new MGPopupDialog.Params(), x -> {
            x.buttons = new HashMap<>(Map.of(
                "Connect", MGHelpers.asAction(() -> parent.joinLobby(popupDialog.getInputString())),
                    "Cancel", MGHelpers.asAction(() -> {
                        layeredPane.remove(layerPanel);
                        layeredPane.repaint();
                    })
            ));
        }));

        layeredPane.add(layerPanel, JLayeredPane.POPUP_LAYER);
        layeredPane.revalidate();
        layeredPane.repaint();
    }

    @NotNull
    private static JPanel getLayerPanel(JLayeredPane layeredPane) {
        JPanel layerPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(getBackground());
                g.fillRect(0, 0, getWidth(), getHeight());
                super.paintComponent(g);
            }
        };
        layerPanel.setOpaque(false);
        layerPanel.setBackground(new Color(67, 67, 67, 100)); // TODO: replace magic numbers
        layerPanel.setBounds(0, 0, layeredPane.getWidth(), layeredPane.getHeight());
        layerPanel.setBounds(0, 0, layeredPane.getWidth(), layeredPane.getHeight());
        // Dummy listener to stop buttons below from catching clicks
        layerPanel.addMouseListener(new java.awt.event.MouseAdapter() {});
        return layerPanel;
    }

    @Override
    public JPanel build() {
        return mainPanel;
    }

    @Override
    public JPanel builderSequence() {
        return this
                .addScreenRegions()
                .addTitle()
                .addControlFlow()
                .build();
    }
}
