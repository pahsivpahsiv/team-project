package interface_adapters.player_connected;

import interface_adapters.ControllerInterface;
import network.messages.NetworkMessage;
import use_case.player_connected.PlayerConnectedInputBoundary;

public class PlayerConnectedController implements ControllerInterface {
    private final PlayerConnectedInputBoundary interactor;

    public PlayerConnectedController(PlayerConnectedInputBoundary interactor) {
        this.interactor = interactor;
    }

    @Override
    public void execute(NetworkMessage input) {
        // interactor.execute();
    }
}
