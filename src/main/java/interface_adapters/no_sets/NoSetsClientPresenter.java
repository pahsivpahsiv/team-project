package interface_adapters.no_sets;

import interface_adapters.PresenterInterface;
import network.messages.NetworkMessage;
import network.messages.message_types.NoSetsMessage;
import use_case.no_sets.NoSetsOutputBoundary;
import use_case.no_sets.SetsOutputData;

public class NoSetsClientPresenter implements NoSetsOutputBoundary {

    private final NoSetsViewModel viewModel;

    public NoSetsClientPresenter(NoSetsViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(SetsOutputData input) {
        NoSetsState state = viewModel.getState();
        state.setField(input.field());
        state.setNewCards(input.added());
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String input) {
        viewModel.getState().setErrorMessage(input);
        viewModel.notifyStateChanged();
    }
}
