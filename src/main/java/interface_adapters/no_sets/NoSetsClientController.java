package interface_adapters.no_sets;

import interface_adapters.clientout.NetworkInputBoundary;
import network.messages.message_types.MessageType;
import use_case.no_sets.NoSetsInputData;

import java.util.ArrayList;

public class NoSetsClientController{
    private final NetworkInputBoundary networkInputBoundary;

    public NoSetsClientController(
            NetworkInputBoundary networkInputBoundary) {
        this.networkInputBoundary = networkInputBoundary;
    }

    public void execute(ArrayList<Integer> field) {
        NoSetsInputData message = new NoSetsInputData(field);
        networkInputBoundary.sendMessage(
                MessageType.NO_SETS, message);
    }
}
