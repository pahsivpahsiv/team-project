package interface_adapters.set_check;

import interface_adapters.clientout.NetworkInputBoundary;
import network.messages.message_types.MessageType;
import network.messages.message_types.SetCheckMessage;
import use_case.set_check.SetCheckInputData;

import java.util.ArrayList;

public class SetCheckClientController {

    private final NetworkInputBoundary networkInputBoundary;

    public SetCheckClientController(NetworkInputBoundary networkInputBoundary) {
        this.networkInputBoundary = networkInputBoundary;
    }

    public void execute(ArrayList<Integer> cards, int id) {
        SetCheckInputData message = new SetCheckInputData(cards, id);
        networkInputBoundary.sendMessage(
                MessageType.SET_CHECK, message);
    }
}
