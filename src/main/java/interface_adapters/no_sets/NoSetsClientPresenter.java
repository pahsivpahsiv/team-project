package interface_adapters.no_sets;

import interface_adapters.ViewManagerModel;
import interface_adapters.board.BoardState;
import interface_adapters.board.BoardViewModel;
import use_case.no_sets.NoSetsOutputBoundary;
import use_case.no_sets.SetsOutputData;

public class NoSetsClientPresenter implements NoSetsOutputBoundary {

    private final BoardViewModel viewModel;

    public NoSetsClientPresenter(BoardViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(SetsOutputData input) {
        BoardState state = viewModel.getState();
        state.setField(input.field());
        state.setNewCards(input.added());
        state.setErrorMessage(null);
        state.setLastEvent(BoardState.BoardEvent.FIELD_REFRESHED);
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String input) {
        viewModel.getState().setErrorMessage(input);
        viewModel.getState().setLastEvent(BoardState.BoardEvent.NO_SETS_REJECTED);
        viewModel.notifyStateChanged();
    }
}
