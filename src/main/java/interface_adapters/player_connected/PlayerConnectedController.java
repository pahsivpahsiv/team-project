package interface_adapters.player_connected;

import network.messages.NetworkMessage;
import use_case.player_connected.PlayerConnectedInputBoundary;

public class PlayerConnectedController {
    private final PlayerConnectedInputBoundary interactor;

    public PlayerConnectedController(PlayerConnectedInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(NetworkMessage input) {
        // interactor.execute();
    }
}
