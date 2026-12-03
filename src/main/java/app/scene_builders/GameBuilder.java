package app.scene_builders;

import ui.components.MGSetCard;
import ui.layout.UIPartition;
import ui.layout.UIPartitionConstants;

import static ui.layout.UIPartitionConstants.*;

import javax.swing.*;
import javax.swing.plaf.basic.BasicBorders;
import java.awt.*;
import java.util.Map;

/**
 * Scene Builder for the game and Set board.
 */
public class GameBuilder implements ISceneBuilder {

    private final AppBuilder parent;
    @Override
    public IAppBuilder getParent() { return parent; }

    public GameBuilder(AppBuilder parent) {
        this.parent = parent;
    }

    private final JPanel mainPanel = new JPanel();

    @Override
    public JPanel getMainPanel() { return mainPanel; }

    private Map<Integer, JPanel> screenRegions;

    public GameBuilder addScreenRegions(){
        var partition = new UIPartition(mainPanel, UIPartitionConstants.get3x3(), UIPartition.ImageType.Default);
        screenRegions = partition.map;

        // Debug to display screen regions
//        for (int i : screenRegions.keySet()){
//            screenRegions.get(i).setBorder(BorderFactory.createDashedBorder(new RadialGradientPaint(0, 0, 1, new float[] { 0, 1 }, new Color[]{ Color.GRAY, Color.GRAY })));
//        }

        return this;
    }

    public GameBuilder addCardArea() {
        var partition = new UIPartition(screenRegions.get(CENTER.getCode()), new int[][]{
                // TODO: These numbers could be made less magic, they're just 0-14 for card indexing purposes
                {  0,   1,   2,   3,   4},
                {  5,   6,   7,   8,   9},
                { 10,  11,  12,  13,  14}, // I put this comma here because it looks nice, no other reason
        }, UIPartition.ImageType.Default, new Insets(15, 15, 15, 15));
        for(int i : partition.map.keySet()) {
            new MGSetCard().graft(partition.map.get(i), null);
        }

        return this;
    }

    public GameBuilder addPlayerInfo() {
        // TODO: implement
        return this;
    }

    public GameBuilder addTimer() {
        // TODO: implement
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
                .addCardArea()
                .addPlayerInfo()
                .addTimer()
                .build();
    }
}
