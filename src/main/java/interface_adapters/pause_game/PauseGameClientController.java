package interface_adapters.pause_game;

import interface_adapters.clientout.NetworkInputBoundary;
import network.messages.MessageType;
import use_case.pause_game.PauseGameAction;
import use_case.pause_game.PauseGameInputData;

public class PauseGameClientController {

    private final NetworkInputBoundary networkInputBoundary;

    public PauseGameClientController(
            NetworkInputBoundary networkInputBoundary) {
        this.networkInputBoundary = networkInputBoundary;
    }

    public void pause() {
        networkInputBoundary.sendMessage(
                MessageType.PAUSE_GAME,
                new PauseGameInputData(PauseGameAction.PAUSE));
    }

    public void resume() {
        networkInputBoundary.sendMessage(
                MessageType.PAUSE_GAME,
                new PauseGameInputData(PauseGameAction.RESUME));
    }
}