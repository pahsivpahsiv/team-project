package interface_adapters.start_game;

import use_case.start_game.StartGameOutputBoundary;
import use_case.start_game.StartGameOutputData;

public class StartGamePresenter
        implements StartGameOutputBoundary {

    private final StartGameViewModel startGameViewModel;

    public StartGamePresenter(
            StartGameViewModel startGameViewModel) {
        this.startGameViewModel = startGameViewModel;
    }

    @Override
    public void prepareSuccessView(StartGameOutputData outputData) {

        StartGameState state = startGameViewModel.getState();

        state.setMode(outputData.getMode());
        state.setStatus(outputData.getStatus());
        state.setTime(outputData.getTime());
        state.setField(outputData.getField());
        state.setGameStarted(true);
        state.setErrorMessage(null);

        startGameViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {

        StartGameState state = startGameViewModel.getState();

        state.setGameStarted(false);
        state.setErrorMessage(errorMessage);

        startGameViewModel.notifyStateChanged();
    }
}