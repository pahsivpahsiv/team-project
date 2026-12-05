package app.scene_builders;

import ui.MGHelpers;
import ui.animation.TheForce;
import ui.components.MGSetCard;
import ui.layout.UIPartition;
import ui.layout.UIPartitionConstants;

import static ui.layout.UIPartitionConstants.*;

import javax.swing.*;
import javax.swing.border.BevelBorder;
import java.awt.*;
import java.util.*;
import java.util.List;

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
        partition.setColumnWeights(new double[]{1, 3, 1});
        partition.setRowWeights(new double[]{1, 3, 1});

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

            var cardParams = new int[] {
                    rand.nextInt(3) + 1,
                    rand.nextInt(3) + 1,
                    rand.nextInt(3) + 1,
                    rand.nextInt(3) + 1
            };
            new MGSetCard().graft(target, MGHelpers.construct(new MGSetCard.Params(), p -> {
                p.setParameters = cardParams;
                p.onClick = x -> selectCard(target, cardParams);
                p.onMouseEnter = x -> { if (!isLocked(target)) TheForce.moveToScale(target, 1.2f, 0.25f); };
                p.onMouseExit = x -> { if (!isLocked(target)) TheForce.moveToScale(target, 1f, 0.25f); };

                //p.onClick = x -> wheee(i);
            }));
        }

        return this;
    }

    private void selectCard(JPanel target, int[] cardParams) {
        if(resolvingSet) return;

        if(selectedCards.containsKey(target)) {
            selectedCards.remove(target);
            target.setBorder(new BevelBorder(BevelBorder.LOWERED, Color.GRAY, Color.WHITE));
        }
        else {
            selectedCards.put(target, cardParams);
            target.setBorder(new BevelBorder(BevelBorder.LOWERED, Color.YELLOW, Color.YELLOW));

            // TODO: IMPLEMENTATION TASK - When a set is selected, do a set check, this is a dummy implementation that assumes 3 card sets
            if(selectedCards.size() == 3) resolveSet(target);

        }
    }

    private void resolveSet(JPanel target) {
        resolvingSet = true;

        int n = selectedCards.size();
        JLayeredPane layer = SwingUtilities.getRootPane(target).getLayeredPane();
        int w = layer.getWidth();
        int h = layer.getHeight();

        int[] remaining = { n };
        int i = 0;
        for (JPanel panel : selectedCards.keySet()) {
            int centerX = w * (i + 1) / (n + 1);
            int centerY = h / 2;
            TheForce.moveCenterToAndScale(panel, new Point(centerX, centerY), 1.6f, () -> { if (remaining[0]-- == 1) checkSet(); }, 0.5f);
            i++;
        }
    }

    private void checkSet() {
        // TODO: IMPLEMENTATION TASK - replace with the real set check use case
        boolean valid = new Random().nextBoolean();

        // as a placeholder they tilt in different directions if it's a "valid" set, feel free to remove this
        float tilt = valid ? 1f : -1f;
        for (JPanel panel : selectedCards.keySet()) {
            TheForce.easeTiltTo(panel, tilt, tilt / 3, 0.25f);
        }

        javax.swing.Timer pause = new javax.swing.Timer(800, e -> resetSelection());
        pause.setRepeats(false);
        pause.start();
    }

    private void resetSelection() {
        for (JPanel panel : selectedCards.keySet()) {
            TheForce.easeTiltTo(panel, 0f, 0f, 0.25f);
            TheForce.moveToScale(panel, 1f, 0.4f); // animates back to its cell and puts it back in the layout
            panel.setBorder(new BevelBorder(BevelBorder.LOWERED, Color.GRAY, Color.WHITE));
        }
        selectedCards.clear();
        resolvingSet = false;
    }

    // TODO: probably move this somewhere else
    /**
     * Cards currently selected, in click order
     */
    private final LinkedHashMap<JPanel, int[]> selectedCards = new LinkedHashMap<>();

    private boolean resolvingSet = false;

    private boolean isLocked(JPanel card) {
        return resolvingSet && selectedCards.containsKey(card);
    }

    public GameBuilder addPlayerInfo() {
        // TODO: implement
        return this;
    }

    public GameBuilder addTimer() {
        // TODO: implement
        return this;
    }

    public GameBuilder addPauseButton() {
        // TODO: IMPLEMENTATION TASK - connect to pause game use case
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
                .addPauseButton()
                .build();
    }
}
