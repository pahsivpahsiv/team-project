package interface_adapters.player_connected;

import interface_adapters.lobby.LobbyState;
import interface_adapters.lobby.LobbyViewModel;
import use_case.player_connected.PlayerConnectedOutputBoundary;
import use_case.player_connected.PlayerConnectedOutputData;

public class PlayerConnectedPresenter implements PlayerConnectedOutputBoundary {

    private final LobbyViewModel viewModel;

    public PlayerConnectedPresenter(LobbyViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(PlayerConnectedOutputData input) {
        LobbyState state = viewModel.getState();
        state.setPlayers(input.usernames());
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String input) {
        viewModel.getState().setErrorMessage(input);
        viewModel.notifyStateChanged();
    }
}
