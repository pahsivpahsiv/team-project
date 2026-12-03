package interface_adapters.set_check;

import interface_adapters.PresenterInterface;
import network.messages.NetworkMessage;
import network.messages.message_types.SetCheckMessage;
import use_case.set_check.SetCheckOutputBoundary;
import use_case.set_check.SetCheckOutputData;

public class SetCheckClientPresenter implements SetCheckOutputBoundary {
    private final SetCheckViewModel viewModel;

    public SetCheckClientPresenter(SetCheckViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(SetCheckOutputData input) {
        SetCheckState state = viewModel.getState();
        state.setField(input.field());
        state.setNewCards(input.added());
        state.setPlayerId(input.id());
        state.setScore(input.score());
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String input) {
        viewModel.getState().setErrorMessage(input);
        viewModel.notifyStateChanged();
    }
}
