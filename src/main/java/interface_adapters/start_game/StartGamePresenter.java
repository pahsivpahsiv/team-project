package interface_adapters.start_game;

import entity.GameState;
import interface_adapters.ViewManagerModel;
import interface_adapters.board.BoardState;
import interface_adapters.board.BoardViewModel;
import use_case.start_game.StartGameOutputBoundary;
import use_case.start_game.StartGameOutputData;

public class StartGamePresenter
        implements StartGameOutputBoundary {

    private final BoardViewModel boardViewModel;
    private final ViewManagerModel viewManagerModel;

    public StartGamePresenter(
            BoardViewModel boardViewModel,
            ViewManagerModel viewManagerModel) {

        this.boardViewModel = boardViewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(StartGameOutputData outputData) {
        System.out.println("(StartGamePresenter) I'm being ran!");
        BoardState state = boardViewModel.getState();

        state.setStatus(outputData.status());
        state.setTime(outputData.time());
        state.setCardMap(outputData.cardMap());
        state.setField(outputData.field());
        state.setErrorMessage(null);
        if (outputData.mode().equals(GameState.GameMode.ANTI_SET)) {
            state.setSetSize(4);
        } else if (outputData.mode().equals(GameState.GameMode.GHOST_SET)) {
            state.setSetSize(6);
        } else {
            state.setSetSize(3);
        }

        state.setLastEvent(BoardState.BoardEvent.GAME_STARTED);

        System.out.println("(StartGamePresenter) Board" + boardViewModel.getState().getField());

        boardViewModel.notifyStateChanged();

        viewManagerModel.setState(BoardViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {

        BoardState state = boardViewModel.getState();

        state.setErrorMessage(errorMessage);

        boardViewModel.notifyStateChanged();
    }
}