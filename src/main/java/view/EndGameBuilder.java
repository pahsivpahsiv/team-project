package view;

import interface_adapters.end_game.EndGameState;
import interface_adapters.end_game.EndGameViewModel;
import interface_adapters.end_game.EndGameViewModelListener;
import interface_adapters.end_game.ScoreboardRow;
import interface_adapters.regular_end_game.RegularEndGameState;
import interface_adapters.regular_end_game.RegularEndGameViewModel;
import interface_adapters.regular_end_game.RegularEndGameViewModelListener;
import ui.MGHelpers;
import ui.SetPalette;
import ui.StripeBG;
import ui.animation.TheForce;
import ui.components.MGButtonPopup;
import ui.layout.PopupLayer;
import ui.layout.UIPartition;
import ui.layout.UIPartitionConstants;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import static java.util.Collections.max;
import static java.util.stream.Collectors.toList;
import static ui.layout.UIPartitionConstants.*;

/**
 * Scene Builder for the end game screen, corresponds to the (early) EndGame and RegularEndGame adapters
 */
public class EndGameBuilder implements ISceneBuilder {
    public static final String VIEW_NAME = EndGameViewModel.VIEW_NAME;

    private final RegularEndGameViewModel regularViewModel;
    private final EndGameViewModel earlyViewModel;
    private final Runnable onReturnToLobby;
    private final Runnable onReturnToMenu;

    private final RegularEndGameViewModelListener regularListener = this::regularStateChanged;
    private final EndGameViewModelListener earlyListener = this::earlyStateChanged;

    private JLabel title;
    private JLabel subtitle;
    private DefaultTableModel scoreboardModel;

    public EndGameBuilder(RegularEndGameViewModel regularViewModel, EndGameViewModel earlyViewModel,
                          Runnable onReturnToLobby, Runnable onReturnToMenu) {
        this.regularViewModel = regularViewModel;
        this.earlyViewModel = earlyViewModel;
        this.onReturnToLobby = onReturnToLobby;
        this.onReturnToMenu = onReturnToMenu;
    }

    @Override
    public void onEnter() {
        regularViewModel.addListener(regularListener);
        earlyViewModel.addListener(earlyListener);
    }

    @Override
    public void onExit() {
        regularViewModel.removeListener(regularListener);
        earlyViewModel.removeListener(earlyListener);
        closePopup();
    }

    private JPanel mainPanel = new JPanel();

    @Override
    public JPanel getMainPanel() { return mainPanel; }

    private Map<Integer, JPanel> screenRegions;

    public EndGameBuilder addScreenRegions() {
        var partition = new UIPartition(mainPanel, new int[][]{
                {NW.getCode(), N.getCode(), NE.getCode()},
                {W.getCode(), CENTER.getCode(), E.getCode()},
                {SW.getCode(), SW.getCode(), SE.getCode()}, // double SW
        }, UIPartition.ImageType.Default);
        partition.setColumnWeights(new double[]{1, 1, 1});
        partition.setRowWeights(new double[]{1, 3, 1});
        screenRegions = partition.map;
        return this;
    }

    public EndGameBuilder addTitle() {
        JPanel north = screenRegions.get(N.getCode());
        north.setLayout(new BoxLayout(north, BoxLayout.Y_AXIS));

        title = new JLabel("Game Over");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 44f));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        subtitle = new JLabel(" ");
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        north.add(title);
        north.add(subtitle);
        return this;
    }

    public EndGameBuilder addScoreboard() {
        scoreboardModel = new DefaultTableModel(new Object[]{"#", "Player", "Score", "Best Time"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(scoreboardModel);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.setPreferredScrollableViewportSize(new Dimension(260, 130));
        table.getColumnModel().getColumn(0).setMaxWidth(48); // rank column, could do with not being hardcoded

        GridBagConstraints fill = new GridBagConstraints();
        fill.fill = GridBagConstraints.BOTH;
        fill.weightx = 1;
        fill.weighty = 1;
        fill.insets = new Insets(16, 0, 16, 0);
        screenRegions.get(CENTER.getCode()).add(new JScrollPane(table), fill);
        return this;
    }

    public EndGameBuilder addControlFlow() {
        JButton toLobby = new JButton("Back to Lobby");
        toLobby.addActionListener(e -> onReturnToLobby.run());

        JButton toMenu = new JButton("Main Menu");
        toMenu.addActionListener(e -> onReturnToMenu.run());

        screenRegions.get(SW.getCode()).add(toLobby);
        screenRegions.get(SW.getCode()).add(toMenu);
        return this;
    }

    /**
     * Fills the scene from whichever state we're entering from (see render methods below)
     */
    public EndGameBuilder addInitialState() {
        RegularEndGameState regular = regularViewModel.getState();
        if (!regular.getRows().isEmpty()) {
            render("Finished!", winner(regular.getWinnerNames()), regular.getRows());
        } else {
            EndGameState early = earlyViewModel.getState();
            render("Game Ended.", endedBy(early.getUsername()), early.getRows());
        }
        return this;
    }

    @Override
    public JPanel build() {
        return StripeBG.seeThrough(mainPanel);
    }

    @Override
    public JPanel builderSequence() {
        mainPanel = new StripeBG(SetPalette.BG.YELLOW, !TheForce.reduceMotion);
        return this
                .addScreenRegions()
                .addTitle()
                .addScoreboard()
                .addControlFlow()
                .addInitialState()
                .build();
    }

    private void regularStateChanged() {
        SwingUtilities.invokeLater(() -> {
            RegularEndGameState s = regularViewModel.getState();
            if (s.getErrorMessage() != null) {
                showError(s.getErrorMessage());
                return;
            }
            render("Finished!", winner(s.getWinnerNames()), s.getRows());
        });
    }

    private void earlyStateChanged() {
        SwingUtilities.invokeLater(() -> {
            EndGameState s = earlyViewModel.getState();
            if (s.getErrorMessage() != null) {
                showError(s.getErrorMessage());
                return;
            }
            render("Game Ended.", endedBy(s.getUsername()), s.getRows());
        });
    }

    private static String endedBy(String username) {
        return username == null || username.isBlank() ? "Ended early." : "Ended early by " + username + ".";
    }

    private PopupLayer openPopup;

    private void showError(String message) {
        closePopup(); // only one at a time
        openPopup = PopupLayer.open(mainPanel);
        new MGButtonPopup().graft(openPopup.content(), MGHelpers.construct(new MGButtonPopup.Params(), p -> {
            p.titleText = "Something went wrong";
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

    private static String winner(ArrayList<String> names) {
        return switch (names.size()) {
            case 0 -> "";
            case 1 -> names.get(0) + " wins!";
            default -> String.join(", ", names.subList(0, names.size() - 1))
                    + " & " + names.get(names.size() - 1) + " win!";
        };
    }

    private void render(String titleText, String subtitleText, ArrayList<ScoreboardRow> rows) {
        title.setText(titleText);
        subtitle.setText(subtitleText);
        scoreboardModel.setRowCount(0);
        for (ScoreboardRow row : rows) {
            scoreboardModel.addRow(new Object[]{row.rank(), row.name(), row.score(), row.bestTime()});
        }
    }
}
