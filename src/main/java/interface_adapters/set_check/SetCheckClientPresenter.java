package interface_adapters.set_check;

import interface_adapters.PresenterInterface;
import network.messages.NetworkMessage;
import network.messages.message_types.SetCheckMessage;

public class SetCheckClientPresenter implements PresenterInterface {
    private final SetCheckViewModel viewModel;

    public SetCheckClientPresenter(SetCheckViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(NetworkMessage input) {
        if (input.getClass().equals(SetCheckMessage.class)) {
            SetCheckMessage realInput = (SetCheckMessage) input;
            SetCheckState state = viewModel.getState();
            state.setField(realInput.field());
            state.setNewCards(realInput.cardIds());
            state.setPlayerId(realInput.playerId());
            state.setScore(realInput.score());
            viewModel.notifyStateChanged();
        }
    }

    @Override
    public void prepareFailureView(NetworkMessage input) {
        if (input.getClass().equals(SetCheckMessage.class)) {
            SetCheckMessage realInput = (SetCheckMessage) input;
            viewModel.getState().setErrorMessage(realInput.errorMessage());
            viewModel.notifyStateChanged();
        }
    }
}
