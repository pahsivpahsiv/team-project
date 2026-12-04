package interface_adapters.start_game;

import interface_adapters.clientout.NetworkInputBoundary;

public class StartGameClientController {

    private final NetworkInputBoundary networkInputBoundary;

    public StartGameClientController(
            NetworkInputBoundary networkInputBoundary) {
        this.networkInputBoundary = networkInputBoundary;
    }

    /**
     * TODO: Fix this.
     * @param gameMode
     * @param hostId
     */
    public void execute(int gameMode, int hostId) {

//        StartGameInputData message =
//                new StartGameInputData(gameMode, hostId);
//
//        networkInputBoundary.sendMessage(
//                MessageType.START_GAME, message);
    }
}