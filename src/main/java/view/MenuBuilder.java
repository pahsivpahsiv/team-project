package view;

import org.jetbrains.annotations.NotNull;
import ui.MGHelpers;
import ui.SetPalette;
import ui.StripeBG;
import ui.animation.TheForce;
import ui.components.MGButtonGroup;
import ui.components.MGPopupDialog;
import ui.layout.PopupLayer;
import ui.layout.UIPartition;
import ui.layout.UIPartitionConstants;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

import static ui.layout.UIPartitionConstants.*;

/**
 * Scene Builder for the main menu that populates buttons and settings.
 */
public class MenuBuilder implements ISceneBuilder {
    public static final String VIEW_NAME = "menu";

    private final Runnable onCreateLobby;
    private final Consumer<String> onJoinLobby;
    private final Runnable onSettings;
    private final Runnable onExit;

    public MenuBuilder(Runnable onCreateLobby, Consumer<String> onJoinLobby,
                       Runnable onSettings, Runnable onExit) {
        this.onCreateLobby = onCreateLobby;
        this.onJoinLobby = onJoinLobby;
        this.onSettings = onSettings;
        this.onExit = onExit;
    }

    private JPanel mainPanel = new JPanel();

    @Override
    public JPanel getMainPanel() { return mainPanel; }

    private Map<Integer, JPanel> screenRegions;

    public MenuBuilder addScreenRegions(){
        var partition = new UIPartition(mainPanel, new int[][]{
                {NW.getCode(), N.getCode(), N.getCode(), NE.getCode()},
                {W.getCode(), E.getCode(), E.getCode(), E.getCode()},
                {S.getCode(), S.getCode(), S.getCode(), S.getCode()},
        }, UIPartition.ImageType.Default);
        partition.setColumnWeights(new double[]{1, 1, 1, 1});
        partition.setRowWeights(new double[]{1, 1, 1, 1});
        screenRegions = partition.map;

        // Debug for loop that allows us to display borders
//        for (int i : screenRegions.keySet()){
//            screenRegions.get(i).setBorder(BorderFactory.createDashedBorder(new RadialGradientPaint(0, 0, 1, new float[] { 0, 1 }, new Color[]{ Color.GRAY, Color.GRAY })));
//        }

        return this;
    }

    public MenuBuilder addTitle(){
        var title = new JLabel("SET");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 64f));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        screenRegions.get(N.getCode()).add(title);

        return this;
    }

    /**
     * Adds the basic menu control flow buttons (including start/exit game)
     * @return
     */
    public MenuBuilder addControlFlow(){
        MGButtonGroup buttonGroup = new MGButtonGroup();
        screenRegions.get(W.getCode()).setLayout(new FlowLayout(FlowLayout.LEFT));
        buttonGroup.graft(screenRegions.get(W.getCode()), MGHelpers.construct(new MGButtonGroup.Params(), p ->
        {
            // figured out how to give consistent order, I have become more powerful
            p.buttons = new LinkedHashMap<>();
            p.buttons.put("Create Lobby", MGHelpers.asAction(onCreateLobby));
            p.buttons.put("Join Lobby", MGHelpers.asAction(this::joinLobbyPopup));
            p.buttons.put("Settings", MGHelpers.asAction(onSettings));
            p.buttons.put("Exit", MGHelpers.asAction(onExit));

            p.axis = BoxLayout.Y_AXIS;
        }));

        return this;
    }

    /**
     * Creates a lobby popup where you can enter a code
     */
    private void joinLobbyPopup(){
        PopupLayer popup = PopupLayer.open(mainPanel);
        MGPopupDialog popupDialog = new MGPopupDialog();
        popupDialog.graft(popup.content(), MGHelpers.construct(new MGPopupDialog.Params(), x -> {
            x.buttons = new LinkedHashMap<>();
            x.buttons.put("Connect", MGHelpers.asAction(() -> {
                String address = popupDialog.getInputString();
                popup.close();
                onJoinLobby.accept(address);
            }));
            x.buttons.put("Cancel", MGHelpers.asAction(popup::close));
        }));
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
                .addTitle()
                .addControlFlow()
                .build();
    }
}
