package interface_adapters.meow_facts;

import interface_adapters.clientout.NetworkInputBoundary;
import network.messages.MessageType;
import use_case.meow_facts.MeowFactsInputData;

/**
 * The controller for the Meow Facts use case.
 */
public class MeowFactsController {

    private final NetworkInputBoundary networkInputBoundary;

    public MeowFactsController(
            NetworkInputBoundary networkInputBoundary) {
        this.networkInputBoundary = networkInputBoundary;
    }

    /**
     * Asks the server for a cat fact. Called when the player enters the lobby.
     */
    public void execute() {
        networkInputBoundary.sendMessage(
                MessageType.MEOW_FACTS, new MeowFactsInputData());
    }

}
