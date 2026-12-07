package interface_adapters.start_game;

import entity.GameState;
import interface_adapters.clientout.NetworkInputBoundary;
import network.messages.MessageType;
import use_case.start_game.StartGameInputData;

public class  StartGameClientController {

    private final NetworkInputBoundary networkInputBoundary;

    public StartGameClientController(
            NetworkInputBoundary networkInputBoundary) {
        this.networkInputBoundary = networkInputBoundary;
    }

    public void execute(GameState.GameMode mode) {
        StartGameInputData inputData =
                new StartGameInputData(mode);

        networkInputBoundary.sendMessage(
                MessageType.START_GAME, inputData);
    }
}
