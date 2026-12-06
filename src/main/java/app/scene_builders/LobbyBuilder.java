package app.scene_builders;

import ui.MGHelpers;
import ui.animation.TheForce;
import ui.components.MGSetCard;
import ui.layout.UIPartition;
import ui.layout.UIPartitionConstants;

import javax.swing.*;
import java.awt.*;
import java.util.Map;
import java.util.Random;

import static ui.layout.UIPartitionConstants.*;

public class LobbyBuilder implements ISceneBuilder {
    private final AppBuilder parent;
    @Override
    public IAppBuilder getParent() { return parent; }

    public LobbyBuilder(AppBuilder parent) {
        this.parent = parent;
    }

    private final JPanel mainPanel = new JPanel();

    @Override
    public JPanel getMainPanel() { return mainPanel; }

    private Map<Integer, JPanel> screenRegions;

    public LobbyBuilder addScreenRegions(){
        var partition = new UIPartition(mainPanel, UIPartitionConstants.get3x3(), UIPartition.ImageType.Default);
        screenRegions = partition.map;

        // Debug to display screen regions
//        for (int i : screenRegions.keySet()){
//            screenRegions.get(i).setBorder(BorderFactory.createDashedBorder(new RadialGradientPaint(0, 0, 1, new float[] { 0, 1 }, new Color[]{ Color.GRAY, Color.GRAY })));
//        }

        return this;
    }

    private UIPartition playerAreaPartition;
    public LobbyBuilder addPlayerArea() {
        // TODO: IMPLEMENTATION TASK - Pass a grid to the playerAreaPartition depending on the number of players;
        // call setPartitionMap on UIPartition to update it with a new size grid.
        // These are sort-of magic numbers but they're basically just supposed to correspond to player indices.
        playerAreaPartition = new UIPartition(screenRegions.get(CENTER.getCode()), new int[][]{
                {0, 1, 2},
                {3, 4, 5},
                {6, 7, 8}
        }, UIPartition.ImageType.Default);
        return this;
    }

    public LobbyBuilder addControlFlow() {
        // TODO: IMPLEMENTATION TASK - Allow the player to leave a network lobby from here
        JButton leaveLobby = new JButton("Leave Lobby");
        leaveLobby.addActionListener(x -> parent.leaveLobby());
        screenRegions.get(SW.getCode()).add(leaveLobby);

        // TODO: IMPLEMENTATION TASK - Hook this to the start game use case
        JButton startGame = new JButton("Start Game"); // TODO: Must only appear on the server, or maybe gray out otherwise
        startGame.addActionListener(x -> parent.startGame());
        screenRegions.get(SW.getCode()).add(startGame);

        return this;
    }

    public LobbyBuilder addMeowFacts() {
        var meowFacts = new JLabel();
        // TODO: IMPLEMENTATION TASK - hook this to the meow facts and populate the jlabel
        screenRegions.get(N.getCode()).add(meowFacts);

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
                .addPlayerArea()
                .addControlFlow()
                .addMeowFacts()
                .build();
    }
}
