package interface_adapters.end_game;

import interface_adapters.clientout.NetworkInputBoundary;
import network.messages.MessageType;
import use_case.end_game.EndGameInputData;

/**
 * The client-side controller for the End Game use case.
 * It sends the request to the server, where the interactor runs.
 */
public class EndGameController {

    private final NetworkInputBoundary networkInputBoundary;

    public EndGameController(NetworkInputBoundary networkInputBoundary) {
        this.networkInputBoundary = networkInputBoundary;
    }

    /**
     * Ends the game early. Called when the player clicks "End game".
     *
     * @param id the id of the player who clicked it
     */
    public void endGame(int id) {
        networkInputBoundary.sendMessage(
                MessageType.EARLY_END_GAME, new EndGameInputData(id));
    }
}
