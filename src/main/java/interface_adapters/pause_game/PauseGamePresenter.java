
package interface_adapters.pause_game;

import entity.GameState;
import interface_adapters.board.BoardState;
import interface_adapters.board.BoardViewModel;
import use_case.pause_game.PauseGameOutputBoundary;
import use_case.pause_game.PauseGameOutputData;

/**
 * Presenter for the Pause Game use case.
 */
public class PauseGamePresenter implements PauseGameOutputBoundary {

    private final BoardViewModel boardViewModel;

    public PauseGamePresenter(BoardViewModel boardViewModel) {
        this.boardViewModel = boardViewModel;
    }

    @Override
    public void prepareSuccessView(PauseGameOutputData outputData) {
        BoardState state = boardViewModel.getState();

        state.setStatus(outputData.status());
        state.setErrorMessage(null);

        state.setLastEvent(outputData.status() == GameState.GameStatus.PAUSED
                ? BoardState.BoardEvent.PAUSED
                : BoardState.BoardEvent.RESUMED);

        boardViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        BoardState state = boardViewModel.getState();

        state.setErrorMessage(errorMessage);
        // so the board doesn't replay whatever the last event was
        state.setLastEvent(BoardState.BoardEvent.NONE);

        boardViewModel.notifyStateChanged();
    }
}
