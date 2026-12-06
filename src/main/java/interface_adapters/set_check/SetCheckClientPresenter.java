package interface_adapters.set_check;

import interface_adapters.board.BoardState;
import interface_adapters.board.BoardViewModel;
import use_case.set_check.SetCheckOutputBoundary;
import use_case.set_check.SetCheckOutputData;

public class SetCheckClientPresenter implements SetCheckOutputBoundary {
    private final BoardViewModel viewModel;

    public SetCheckClientPresenter(BoardViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(SetCheckOutputData input) {
        BoardState state = viewModel.getState();
        state.setField(input.field());
        state.setNewCards(input.added());
        state.setPlayerId(input.id());
        state.setScore(input.id(), input.score());
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String input) {
        viewModel.getState().setErrorMessage(input);
        viewModel.notifyStateChanged();
    }
}
