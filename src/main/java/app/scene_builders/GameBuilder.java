package app.scene_builders;

import ui.MGHelpers;
import ui.animation.TheForce;
import ui.components.MGSetCard;
import ui.layout.UIPartition;
import ui.layout.UIPartitionConstants;

import static ui.layout.UIPartitionConstants.*;

import javax.swing.*;
import java.awt.*;
import java.util.Map;
import java.util.Random;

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

    private UIPartition cardArea;
    public GameBuilder addCardArea() {
        cardArea = new UIPartition(screenRegions.get(CENTER.getCode()), new int[][]{
                // TODO: These numbers could be made less magic, they're just 0-14 for card indexing purposes
                {  0,   1,   2,   3,   4},
                {  5,   6,   7,   8,   9},
                { 10,  11,  12,  13,  14}, // I put this comma here because it looks nice, no other reason
        }, UIPartition.ImageType.Default, new Insets(15, 15, 15, 15));
        for(int i : cardArea.map.keySet()) {
            JPanel target = cardArea.map.get(i);
            Random rand = new Random(); // TODO: replace with the actual set parameter source

            // Let the tilted card show the ground shadow instead of the cell's rectangle.
            target.setOpaque(false);

            new MGSetCard().graft(target, MGHelpers.construct(new MGSetCard.Params(), p -> {
                p.setParameters = new int[] {
                        rand.nextInt(3) + 1,
                        rand.nextInt(3) + 1,
                        rand.nextInt(3) + 1,
                        rand.nextInt(3) + 1
                };
//                p.onClick = x ->
                p.onMouseEnter = x -> TheForce.moveToScale(target, 1.2f, 0.25f);
                p.onMouseExit = x -> TheForce.moveToScale(target, 1f, 0.25f);

                //p.onClick = x -> wheee(i);
            }));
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

    private void setLock(int index){
        TheForce.moveToPos(cardArea.map.get(index), pointOffscreen(cardArea.map.get(index)), 1f);
    }

    private Point pointOffscreen(JPanel panel) {
        JLayeredPane layer = SwingUtilities.getRootPane(panel).getLayeredPane();
        Rectangle bounds = SwingUtilities.convertRectangle(panel.getParent(), panel.getBounds(), layer);
        double dx = bounds.getCenterX() - layer.getWidth() / 2.0;
        double dy = bounds.getCenterY() - layer.getHeight() / 2.0;

        double length = Math.hypot(dx, dy);
        if (length < 1) { dx = 0; dy = -1; length = 1; } // dead centre: go up

        double distance = Math.hypot(layer.getWidth(), layer.getHeight());
        return new Point(bounds.x + (int) (dx / length * distance), bounds.y + (int) (dy / length * distance));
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
