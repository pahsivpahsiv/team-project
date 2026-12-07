package interface_adapters.regular_end_game;

import interface_adapters.end_game.ScoreboardRow;
import use_case.regular_end_game.PlayerResult;
import use_case.regular_end_game.RegularEndGameOutputBoundary;
import use_case.regular_end_game.RegularEndGameOutputData;

import java.util.ArrayList;
import java.util.Comparator;

/**
 * The presenter for the Regular End Game use case.
 */
public class RegularEndGamePresenter implements RegularEndGameOutputBoundary {

    private final RegularEndGameViewModel regularEndGameViewModel;

    public RegularEndGamePresenter(RegularEndGameViewModel regularEndGameViewModel) {
        this.regularEndGameViewModel = regularEndGameViewModel;
    }

    @Override
    public void prepareSuccessView(RegularEndGameOutputData outputData) {
        ArrayList<PlayerResult> sorted = new ArrayList<>(outputData.results());
        sorted.sort(Comparator.comparingInt(PlayerResult::score).reversed());

        ArrayList<ScoreboardRow> rows = new ArrayList<>();
        ArrayList<String> winnerNames = new ArrayList<>();
        for (int i = 0; i < sorted.size(); i++) {
            PlayerResult result = sorted.get(i);
            // Tied players share ranks
            int rank = (i > 0 && result.score() == sorted.get(i - 1).score())
                    ? rows.get(i - 1).rank()
                    : i + 1;
            rows.add(new ScoreboardRow(rank, result.username(), result.score(),
                    ScoreboardRow.formatTime(result.bestTime())));

            if (outputData.winnerIds().contains(result.id())) {
                winnerNames.add(result.username());
            }
        }


        RegularEndGameState state = regularEndGameViewModel.getState();
        state.setRows(rows);
        state.setWinnerNames(winnerNames);
        state.setTimePlayed(outputData.timePlayed());
        state.setErrorMessage(null);
        regularEndGameViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String message) {
        regularEndGameViewModel.getState().setErrorMessage(message);
        regularEndGameViewModel.notifyStateChanged();
    }
}
