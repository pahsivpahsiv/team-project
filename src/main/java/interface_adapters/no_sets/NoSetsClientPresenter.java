package interface_adapters.no_sets;

import interface_adapters.PresenterInterface;
import network.messages.NetworkMessage;
import network.messages.message_types.NoSetsMessage;

public class NoSetsClientPresenter implements PresenterInterface {

    private final NoSetsViewModel viewModel;

    public NoSetsClientPresenter(NoSetsViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(NetworkMessage input) {
        if (input.getClass().equals(NoSetsMessage.class)) {
            NoSetsMessage realInput = (NoSetsMessage) input;
            NoSetsState state = viewModel.getState();
            state.setField(realInput.fieldPositions());
            state.setNewCards(realInput.newCards());
            viewModel.notifyStateChanged();
        }
    }

    @Override
    public void prepareFailureView(NetworkMessage input) {
        if (input.getClass().equals(NoSetsMessage.class)) {
            NoSetsMessage realInput = (NoSetsMessage) input;
            viewModel.getState().setErrorMessage(realInput.errorMessage());
            viewModel.notifyStateChanged();
        }
    }
}
