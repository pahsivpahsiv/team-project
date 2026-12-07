package view;

import data_access.FileSettingsDataAccessObject;
import entity.GameState;
import interface_adapters.board.BoardViewModelListener;
import interface_adapters.lobby.LobbyState;
import interface_adapters.lobby.LobbyViewModel;
import interface_adapters.lobby.LobbyViewModelListener;
import interface_adapters.meow_facts.MeowFactsController;
import interface_adapters.start_game.StartGameClientController;
import ui.SetPalette;
import ui.StripeBG;
import ui.animation.TheForce;
import ui.layout.UIPartition;
import ui.layout.UIPartitionConstants;

import javax.swing.*;
import java.awt.Color;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Map;

import static ui.layout.UIPartitionConstants.*;

public class LobbyBuilder implements ISceneBuilder, LobbyViewModelListener {
    private final LobbyViewModel viewModel;
    private final StartGameClientController startGameController;
    private final MeowFactsController meowFactsController;
    private final Runnable onLeave;
    private GameState.GameMode mode;

    private JButton startGame;
    private JLabel meowFact;

    public LobbyBuilder(LobbyViewModel viewModel, StartGameClientController startGameController,
                        MeowFactsController meowFactsController, Runnable onLeave, GameState.GameMode mode) {
        this.viewModel = viewModel;
        this.startGameController = startGameController;
        this.meowFactsController = meowFactsController;
        this.onLeave = onLeave;
        this.mode = mode;
    }

    @Override
    public void onEnter() { viewModel.addListener(this); }

    @Override
    public void onExit() { viewModel.removeListener(this); }

    private JPanel mainPanel = new JPanel();

    @Override
    public JPanel getMainPanel() { return mainPanel; }

    private Map<Integer, JPanel> screenRegions;

    public LobbyBuilder addScreenRegions(){
        var partition = new UIPartition(mainPanel, new int[][]{
                {N.getCode(), N.getCode(), N.getCode()}, // two N
                {W.getCode(), CENTER.getCode(), E.getCode()},
                {SW.getCode(), S.getCode(), SE.getCode()},
        }, UIPartition.ImageType.Default);
        screenRegions = partition.map;

        // Debug to display screen regions
//        for (int i : screenRegions.keySet()){
//            screenRegions.get(i).setBorder(BorderFactory.createDashedBorder(new RadialGradientPaint(0, 0, 1, new float[] { 0, 1 }, new Color[]{ Color.GRAY, Color.GRAY })));
//        }

        return this;
    }

    private UIPartition playerAreaPartition;
    public LobbyBuilder addPlayerArea() {
        playerAreaPartition = new UIPartition(screenRegions.get(CENTER.getCode()), new int[][]{
                {0, 1, 2}, // magic numbers correspond to player indices, this is a bit of a template size too
                {3, 4, 5}, // and it'll be modified with refreshPlayers
                {6, 7, 8}, // this comma isn't here for any reason I just like how it looks
        }, UIPartition.ImageType.Default);
        refreshPlayers();
        return this;
    }

    public LobbyBuilder addControlFlow() {
        JButton leaveLobby = new JButton("Leave Lobby");
        leaveLobby.addActionListener(x -> onLeave.run());
        screenRegions.get(SW.getCode()).add(leaveLobby);

        startGame = new JButton("Start Game");
        System.out.println("(LobbyBuilder) " + mode);
        startGame.addActionListener(x ->
                startGameController.execute(mode));
        startGame.setEnabled(viewModel.getState().isHost());
        screenRegions.get(SW.getCode()).add(startGame);

        return this;
    }


    public LobbyBuilder addMeowFacts() {
        meowFact = new JLabel();
        meowFact.setFont(meowFact.getFont().deriveFont(22f));
        meowFact.setOpaque(true);
        meowFact.setBackground(SetPalette.cardFace());
        meowFact.setForeground(Color.BLACK); // the card face is light in both themes
        meowFact.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(SetPalette.CARD_EDGE, 2),
                BorderFactory.createEmptyBorder(16, 24, 16, 24)));
        showMeowFact(viewModel.getState().getMeowFact());
        screenRegions.get(N.getCode()).add(meowFact);
        meowFactsController.execute();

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
                .addPlayerArea()
                .addControlFlow()
                .addMeowFacts()
                .build();
    }

    @Override
    public void stateChanged() {
        SwingUtilities.invokeLater(() -> {
            LobbyState s = viewModel.getState();
            mode = s.getMode();
            showMeowFact(s.getMeowFact());
            startGame.setEnabled(s.isHost());
            refreshPlayers();
            if (s.getErrorMessage() != null) JOptionPane.showMessageDialog(mainPanel, s.getErrorMessage());
        });
    }

    private void showMeowFact(String fact) {
        meowFact.setText(wrapped(fact));
        meowFact.setVisible(fact != null && !fact.isBlank()); // no empty box while the fact loads
    }

    private void refreshPlayers() {
        List<String> players = viewModel.getState().getPlayers();
        for (int i = 0; i < playerAreaPartition.map.size(); i++) {
            JPanel cell = playerAreaPartition.map.get(i);
            cell.removeAll();
            if (i < players.size()) cell.add(new JLabel(players.get(i)));
            cell.revalidate();
            cell.repaint();
        }
    }

    // Apparently this is how you wrap a JLabel??
    private static String wrapped(String text) {
        String safe = text == null ? "" : text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        return "<html><div style='width: 640px; text-align: center'>" + safe + "</div></html>";
    }
}
