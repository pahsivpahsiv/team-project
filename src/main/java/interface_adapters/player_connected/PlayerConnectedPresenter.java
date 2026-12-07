package interface_adapters.player_connected;

import use_case.player_connected.PlayerConnectedOutputBoundary;
import use_case.player_connected.PlayerConnectedOutputData;

public class PlayerConnectedPresenter implements PlayerConnectedOutputBoundary {

    private PlayerConnectedViewModel viewModel;

    public PlayerConnectedPresenter(PlayerConnectedViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(PlayerConnectedOutputData input) {
        var state = viewModel.getState();
        state.setPlayerId(input.playerId());
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String input) {
        viewModel.getState().setErrorMessage(input);
        viewModel.notifyStateChanged();
    }
}
