package interface_adapters.pause_game;

import interface_adapters.clientout.NetworkInputBoundary;
import network.messages.MessageType;
import use_case.pause_game.PauseGameAction;
import use_case.pause_game.PauseGameInputData;

/**
 * The controller for the Pause Game use case.
 */
public class PauseGameController {

    private final NetworkInputBoundary networkInputBoundary;

    public PauseGameController(
            NetworkInputBoundary networkInputBoundary) {
        this.networkInputBoundary = networkInputBoundary;
    }

    public void pause() {
        PauseGameInputData inputData =
                new PauseGameInputData(PauseGameAction.PAUSE);

        networkInputBoundary.sendMessage(
                MessageType.PAUSE_GAME, inputData);
    }

    public void resume() {
        PauseGameInputData inputData =
                new PauseGameInputData(PauseGameAction.RESUME);

        networkInputBoundary.sendMessage(
                MessageType.PAUSE_GAME, inputData);
    }
}