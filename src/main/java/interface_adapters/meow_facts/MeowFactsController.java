package interface_adapters.meow_facts;

import interface_adapters.clientout.NetworkInputBoundary;
import network.messages.MessageType;

/**
 * The controller for the Meow Facts use case.
 */
public class MeowFactsController {

    private final NetworkInputBoundary networkInputBoundary;

    public MeowFactsController(
            NetworkInputBoundary networkInputBoundary) {
        this.networkInputBoundary = networkInputBoundary;
    }

    public void execute() {
        networkInputBoundary.sendMessage(
                MessageType.MEOW_FACTS, null);
    }

}
