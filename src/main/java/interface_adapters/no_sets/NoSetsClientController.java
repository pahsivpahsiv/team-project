package interface_adapters.no_sets;

import interface_adapters.ControllerInterface;
import interface_adapters.clientout.NetworkInputBoundary;
import network.messages.ClientMessage;
import network.messages.message_types.MessageType;
import network.messages.message_types.NoSetsMessage;

import java.util.ArrayList;

public class NoSetsClientController{
    private final NetworkInputBoundary networkInputBoundary;

    public NoSetsClientController(
            NetworkInputBoundary networkInputBoundary) {
        this.networkInputBoundary = networkInputBoundary;
    }

    public void execute(ArrayList<Integer> field) {
        NoSetsMessage message = new NoSetsMessage(field, null, "");
        networkInputBoundary.sendMessage(
                MessageType.NO_SETS, message);
    }
}
