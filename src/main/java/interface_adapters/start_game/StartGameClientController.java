package interface_adapters.start_game;

import interface_adapters.clientout.NetworkInputBoundary;
import network.messages.message_types.MessageType;
import network.messages.message_types.StartGameMessage;

public class StartGameClientController {

    private final NetworkInputBoundary networkInputBoundary;

    public StartGameClientController(
            NetworkInputBoundary networkInputBoundary) {
        this.networkInputBoundary = networkInputBoundary;
    }

    public void execute(int gameMode, int hostId) {

        StartGameMessage message =
                new StartGameMessage(gameMode, hostId);

        networkInputBoundary.sendMessage(
                MessageType.START_GAME, message);
    }
}