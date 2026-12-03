package interface_adapters.regular_end_game;

import use_case.regular_end_game.RegularEndGameOutputBoundary;
import use_case.regular_end_game.RegularEndGameOutputData;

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
        RegularEndGameState state = regularEndGameViewModel.getState();
        state.setResults(outputData.getResults());
        state.setWinnerIds(outputData.getWinnerIds());
        state.setTimePlayed(outputData.getTimePlayed());
        state.setErrorMessage(null);
        regularEndGameViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String message) {
        regularEndGameViewModel.getState().setErrorMessage(message);
        regularEndGameViewModel.notifyStateChanged();
    }
}
