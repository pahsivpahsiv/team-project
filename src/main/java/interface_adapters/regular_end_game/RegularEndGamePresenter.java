package interface_adapters.regular_end_game;

import interface_adapters.end_game.ScoreboardRow;
import use_case.regular_end_game.PlayerResult;
import use_case.regular_end_game.RegularEndGameOutputBoundary;
import use_case.regular_end_game.RegularEndGameOutputData;

import java.util.ArrayList;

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
        ArrayList<ScoreboardRow> rows = ScoreboardRow.ranked(outputData.results());
        ArrayList<String> winnerNames = new ArrayList<>();

        for (PlayerResult result : outputData.results()) {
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
