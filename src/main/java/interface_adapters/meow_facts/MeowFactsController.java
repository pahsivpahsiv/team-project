package interface_adapters.meow_facts;

import interface_adapters.ControllerInterface;
import interface_adapters.clientout.NetworkInputBoundary;
import network.messages.NetworkMessage;
import network.messages.message_types.MessageType;
import network.messages.message_types.StartGameMessage;
import use_case.meow_facts.MeowFactsInputBoundary;
import use_case.meow_facts.MeowFactsOutputBoundary;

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
