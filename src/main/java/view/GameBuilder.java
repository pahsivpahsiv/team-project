package view;

import interface_adapters.board.BoardState;
import interface_adapters.board.BoardViewModel;
import interface_adapters.board.BoardViewModelListener;
import interface_adapters.end_game.EndGameController;
import interface_adapters.no_sets.NoSetsClientController;
import interface_adapters.set_check.SetCheckClientController;
import interface_adapters.pause_game.PauseGameClientController;
import interface_adapters.settings.SettingsViewModel;
import ui.MGHelpers;
import ui.SetPalette;
import ui.StripeBG;
import ui.animation.TheForce;
import ui.components.MGButtonPopup;
import ui.components.MGSetCard;
import ui.layout.PopupLayer;
import ui.layout.UIPartition;
import ui.layout.UIPartitionConstants;

import static ui.layout.UIPartitionConstants.*;

import javax.swing.*;
import javax.swing.border.BevelBorder;
import java.awt.*;
import java.util.*;
import java.util.List;

/**
 * Scene Builder for the game and Set board (corresponds to the board interface adapter set for name shenanigan reasons)
 */
public class GameBuilder implements ISceneBuilder, BoardViewModelListener {

    private final BoardViewModel viewModel;
    private final SettingsViewModel settingsViewModel;
    private final SetCheckClientController setCheckController;
    private final NoSetsClientController noSetsController;
    private final PauseGameClientController pauseController;
    private final EndGameController endGameController;

    public GameBuilder(BoardViewModel viewModel,
                       SettingsViewModel settingsViewModel,
                       SetCheckClientController setCheckController,
                       NoSetsClientController noSetsController,
                       PauseGameClientController pauseController,
                       EndGameController endGameController) {
        this.viewModel = viewModel;
        this.settingsViewModel = settingsViewModel;
        this.setCheckController = setCheckController;
        this.noSetsController = noSetsController;
        this.pauseController = pauseController;
        this.endGameController = endGameController;
    }

    @Override
    public void onEnter() {
        viewModel.addListener(this);
        selectedCards.clear();
        cardIdOf.clear();
        resolvingSet = false;
        flyInDone = false;
        resultArrived = false;
    }

    @Override
    public void onExit() {
        viewModel.removeListener(this);
        if (clockTicker != null) clockTicker.stop();
        closePopup();
        hidePauseOverlay();
    }

    private JPanel mainPanel = new JPanel();

    @Override
    public JPanel getMainPanel() { return mainPanel; }

    private Map<Integer, JPanel> screenRegions;

    public GameBuilder addScreenRegions(){
        var partition = new UIPartition(mainPanel, UIPartitionConstants.get3x3(), UIPartition.ImageType.Default);
        screenRegions = partition.map;
        partition.setColumnWeights(new double[]{1, 5, 1});
        partition.setRowWeights(new double[]{1, 5, 1});
        screenRegions.values().forEach(region -> region.setOpaque(false));

        // Debug to display screen regions
//        for (int i : screenRegions.keySet()){
//            screenRegions.get(i).setBorder(BorderFactory.createDashedBorder(new RadialGradientPaint(0, 0, 1, new float[] { 0, 1 }, new Color[]{ Color.GRAY, Color.GRAY })));
//        }

        return this;
    }

    private UIPartition cardArea;
    private final Map<JPanel, Integer> cardIdOf = new HashMap<>();
    public GameBuilder addCardArea() {
        cardArea = new UIPartition(screenRegions.get(CENTER.getCode()), new int[][]{
                // TODO: These numbers could be made less magic, they're just 0-14 for card indexing purposes
                {  0,   3,   6,   9,   12},
                {  1,   4,   7,   10,   13},
                { 2,  5,  8,  11,  14}, // I put this comma here because it looks nice, no other reason
        }, UIPartition.ImageType.Default, new Insets(15, 15, 15, 15));
        for(int i : cardArea.map.keySet()) {
            JPanel target = cardArea.map.get(i);
            target.setOpaque(false); // necessary for the shadow
        }
        LinkedHashMap<Integer, int[]> fieldMap =
                new LinkedHashMap<>();
        for (int id : viewModel.getState().getField()) {
            fieldMap.put(id, viewModel.getState().getCardMap().get(id));
        }
        applyField(fieldMap);

        return this;
    }

    /**
     * Binds a card into a slot on the board, used whenever cards are swapped for any reason (and on init)
     * @param target
     * @param attributes
     */
    private void bindCard(JPanel target, int id, int[] attributes) {
        target.removeAll(); // clears the slot first
        cardIdOf.put(target, id);
        new MGSetCard().graft(target, MGHelpers.construct(new MGSetCard.Params(), p -> {
            p.setParameters = attributes;
            p.colorblind = settingsViewModel.getState().isColorblind();
            p.onClick = x -> selectCard(target);
            p.onMouseEnter = x -> { if (!isLocked(target)) TheForce.moveToScale(target, 1.2f, 0.25f); };
            p.onMouseExit = x -> { if (!isLocked(target)) TheForce.moveToScale(target, 1f, 0.25f); };
        }));
        target.revalidate();
        target.repaint();
    }

    private void selectCard(JPanel target) {
        if(resolvingSet) return;

        if(selectedCards.containsKey(target)) {
            selectedCards.remove(target);
            target.setBorder(null);
        }
        else {
            selectedCards.put(target, cardIdOf.get(target));
            target.setBorder(BorderFactory.createLineBorder(SetPalette.SELECTION, 4, true));

            // depends on the type of Set we're playing
            if(selectedCards.size() == viewModel.getState().getSetSize()) resolveSet(target);
        }
    }

    private void resolveSet(JPanel target) {
        resolvingSet = true;
        flyInDone = false;
        resultArrived = false;

        // Send the request FIRST: the network round trip overlaps the fly-in animation.
        setCheckController.execute(new ArrayList<>(selectedCards.values()),
                viewModel.getState().getPlayerId());

        int n = selectedCards.size();
        JLayeredPane layer = SwingUtilities.getRootPane(target).getLayeredPane();
        int w = layer.getWidth();
        int h = layer.getHeight();

        int cardWidth = Math.max(1, target.getWidth());
        float scale = Math.min(1.6f, (w / (float) (n + 1)) * 0.9f / cardWidth);

        int[] remaining = { n };
        int i = 0;
        for (JPanel panel : selectedCards.keySet()) {
            int centerX = w * (i + 1) / (n + 1);
            int centerY = h / 2;
            TheForce.moveCenterToAndScale(panel, new Point(centerX, centerY), scale, () -> {
                if (remaining[0]-- == 1) { flyInDone = true; playOutcomeIfReady(); }
            }, 0.5f);
            i++;
        }
    }

    @Override
    public void stateChanged() {
        // Presenters call this on the GameQueue thread. Swing and TheForce must only run on the EDT.
        SwingUtilities.invokeLater(this::onStateChanged);
    }

    private void onStateChanged() {
        BoardState state = viewModel.getState();
        LinkedHashMap<Integer, int[]> fieldMap =
                new LinkedHashMap<>();
        for (int id : viewModel.getState().getField()) {
            fieldMap.put(id, viewModel.getState().getCardMap().get(id));
        }
        switch (state.getLastEvent()) {
            case SET_ACCEPTED -> { pendingValid = true;  resultArrived = true; playOutcomeIfReady(); }
            case SET_REJECTED -> { pendingValid = false; resultArrived = true; playOutcomeIfReady(); }
            case NO_SETS_REJECTED -> showMessage("No sets?", state.getErrorMessage());
            case SET_TAKEN_BY_OTHER, FIELD_REFRESHED -> {
                // Someone else took a set (or No-sets dealt more). If it used one of my selected cards, drop my selection.
                if (!resolvingSet && overlapsSelection(state.getLastCards())) resetSelection();
                if (!resolvingSet) applyField(fieldMap); // otherwise applied after my own outcome
            }
            case PAUSED -> {
                pauseClock();
                showPauseOverlay();
            }
            case RESUMED -> {
                resumeClock();
                hidePauseOverlay();
            }
            default -> { }
        }
    }

    /**
     * waits for fly-in and server answer
     */
    private void playOutcomeIfReady() {
        if (!flyInDone || !resultArrived) return;
        boolean valid = pendingValid;

        float tilt = valid ? 1f : -1f;
        for (JPanel panel : selectedCards.keySet()) {
            TheForce.easeTiltTo(panel, tilt, tilt / 3, 0.25f);
        }

        LinkedHashMap<Integer, int[]> fieldMap =
                new LinkedHashMap<>();
        for (int id : viewModel.getState().getField()) {
            fieldMap.put(id, viewModel.getState().getCardMap().get(id));
        }
        javax.swing.Timer pause = new javax.swing.Timer(800, e -> {
            resetSelection();
            applyField(fieldMap);
        });
        pause.setRepeats(false);
        pause.start();
    }

    private void resetSelection() {
        for (JPanel panel : selectedCards.keySet()) {
            TheForce.easeTiltTo(panel, 0f, 0f, 0.25f);
            TheForce.moveToScale(panel, 1f, 0.4f); // animates back to its cell and puts it back in the layout
            panel.setBorder(null);
        }
        selectedCards.clear();
        resolvingSet = false;
    }

    /**
     * Replaces all empty cardMap slots with new cards and keeps existing ones idempotent, maintains ids, all the good
     * stuff one might expect such a method to do! if it works
     * @param field ids of cards on the field mapped to characteristics
     */
    private void applyField(LinkedHashMap<Integer, int[]> field) {
        // haha look at me aren't I clever I know my data types haha haha aaaaaaaaaaa
        ArrayDeque<JPanel> freeSlots = new ArrayDeque<>();
        for (int i = 0; i < cardArea.map.size(); i++) {
            JPanel slot = cardArea.map.get(i);
            Integer shown = cardIdOf.get(slot);
            if (shown == null || !field.containsKey(shown)) {
                cardIdOf.remove(slot); // TODO: have the card grow wings and fly away or something equivalent
                slot.removeAll();
                slot.repaint();
                freeSlots.add(slot);
            }
        }
        HashSet<Integer> onBoard = new HashSet<>(cardIdOf.values());
        for (Map.Entry<Integer, int[]> card : field.entrySet()) {
            if (!onBoard.contains(card.getKey())) bindCard( // thank you IntelliJ for making me split this onto two lines
                    Objects.requireNonNull(freeSlots.poll()), card.getKey(), card.getValue());
            // TODO: have the card fly in from the deck
        }
    }

    private boolean overlapsSelection(List<Integer> claimed) {
        for (int id : selectedCards.values()) if (claimed.contains(id)) return true;
        return false;
    }

    // TODO: probably move this somewhere else
    /**
     * Cards currently selected, in click order
     */
    private final LinkedHashMap<JPanel, Integer> selectedCards = new LinkedHashMap<>();

    /**
     * When a set is resolving
     */
    private boolean resolvingSet = false;

    /**
     * When a fly-in finishes
     */
    private boolean flyInDone = false;

    /**
     * When stateChanged() is called
     */
    private boolean resultArrived = false;

    /**
     * Whether the set is valid (stored in a variable because it needs to be network-safe)
     */
    private boolean pendingValid = false;

    private boolean isLocked(JPanel card) {
        return resolvingSet && selectedCards.containsKey(card);
    }

    private JLabel timerLabel;
    private javax.swing.Timer clockTicker;
    private long startNanos;
    private long pausedNanos;
    private long pauseStartedNanos = -1;

    public GameBuilder addTimer() {
        timerLabel = new JLabel("0:00");
        timerLabel.setFont(timerLabel.getFont().deriveFont(Font.BOLD, 32f));
        timerLabel.setForeground(SetPalette.BG_TEXT);
        screenRegions.get(N.getCode()).add(timerLabel);

        startNanos = System.nanoTime();
        pausedNanos = 0;
        pauseStartedNanos = -1;

        clockTicker = new javax.swing.Timer(250, e -> timerLabel.setText(formatElapsed()));
        clockTicker.start();
        return this;
    }

    private void pauseClock() {
        if (pauseStartedNanos < 0) pauseStartedNanos = System.nanoTime();
    }

    private void resumeClock() {
        if (pauseStartedNanos >= 0) {
            pausedNanos += System.nanoTime() - pauseStartedNanos;
            pauseStartedNanos = -1;
        }
    }

    private String formatElapsed() {
        long now = pauseStartedNanos >= 0 ? pauseStartedNanos : System.nanoTime();
        long seconds = (now - startNanos - pausedNanos) / 1_000_000_000L;
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }

    /**
     * Grays out the board while the game is paused. Resume only asks the server; the overlay closes on the
     * RESUMED event, so it closes for every player at once.
     */
     private PopupLayer pauseOverlay;

    private void showPauseOverlay() {
        if (pauseOverlay != null) return;
        closePopup();
        pauseOverlay = PopupLayer.open(mainPanel);
        new MGButtonPopup().graft(pauseOverlay.content(), MGHelpers.construct(new MGButtonPopup.Params(), p -> {
            p.titleText = "Paused";
            p.messageText = "The game has been paused.";
            p.buttons.put("Resume", MGHelpers.asAction(pauseController::resume));
        }));
    }

    private void hidePauseOverlay() {
        if (pauseOverlay != null) {
            pauseOverlay.close();
            pauseOverlay = null;
        }
    }

    public GameBuilder addPlayerInfo() {
        // TODO: implement
        return this;
    }

    public GameBuilder addPauseButton() {
        JButton pause = new JButton("Pause");
        pause.addActionListener(e -> {
            if (viewModel.getState().isPaused()) pauseController.resume();
            else pauseController.pause();
        });
        screenRegions.get(NW.getCode()).add(pause);
        return this;
    }

    public GameBuilder addNoSetsButton() {
        JButton noSets = new JButton("No sets!");
        noSets.addActionListener(e -> noSetsController.execute());
        screenRegions.get(SE.getCode()).add(noSets);
        return this;
    }

    private PopupLayer openPopup;

    public GameBuilder addEndGameButton() {
        JButton endGame = new JButton("End Game");
        endGame.addActionListener(e -> {
            if (openPopup != null) return; // already asking
            openPopup = PopupLayer.open(mainPanel);
            new MGButtonPopup().graft(openPopup.content(), MGHelpers.construct(new MGButtonPopup.Params(), p -> {
                p.titleText = "End Game";
                p.messageText = "End the game for everyone?";
                p.buttons.put("End Game", MGHelpers.asAction(() -> {
                    closePopup();
                    endGameController.endGame(viewModel.getState().getPlayerId());
                }));
                p.buttons.put("Cancel", MGHelpers.asAction(this::closePopup));
            }));
        });
        screenRegions.get(NE.getCode()).add(endGame);
        return this;
    }

    private void showMessage(String title, String message) {
        if (pauseOverlay != null) return; // the pause overlay takes priority
        closePopup(); // only one at a time
        openPopup = PopupLayer.open(mainPanel);
        new MGButtonPopup().graft(openPopup.content(), MGHelpers.construct(new MGButtonPopup.Params(), p -> {
            p.titleText = title;
            p.messageText = message;
            p.buttons.put("OK", MGHelpers.asAction(this::closePopup));
        }));
    }

    private void closePopup() {
        if (openPopup != null) {
            openPopup.close();
            openPopup = null;
        }
    }

    @Override
    public JPanel build() {
        return mainPanel;
    }

    @Override
    public JPanel builderSequence() {
        mainPanel = new StripeBG(SetPalette.BG.GREEN, !TheForce.reduceMotion);
        return this
                .addScreenRegions()
                .addCardArea()
                .addPlayerInfo()
                .addTimer()
                .addPauseButton()
                .addNoSetsButton()
                .addEndGameButton()
                .build();
    }
}
