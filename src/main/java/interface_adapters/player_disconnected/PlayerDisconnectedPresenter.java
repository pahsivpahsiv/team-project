package interface_adapters.player_disconnected;

import interface_adapters.lobby.LobbyState;
import interface_adapters.lobby.LobbyViewModel;
import use_case.player_disconnected.PlayerDisconnectedOutputBoundary;
import use_case.player_disconnected.PlayerDisconnectedOutputData;

public class PlayerDisconnectedPresenter implements PlayerDisconnectedOutputBoundary {

    private final LobbyViewModel viewModel;

    public PlayerDisconnectedPresenter(LobbyViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(PlayerDisconnectedOutputData outputData) {
        LobbyState state = viewModel.getState();
        state.setPlayers(outputData.usernames());
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String message) {
        viewModel.getState().setErrorMessage(message);
        viewModel.notifyStateChanged();
    }
}
