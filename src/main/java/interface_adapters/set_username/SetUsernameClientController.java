
package interface_adapters.set_username;

import interface_adapters.clientout.NetworkInputBoundary;
import network.messages.message_types.MessageType;
import network.messages.message_types.SetUsernameMessage;
import use_case.set_username.SetUsernameInputData;

public class SetUsernameClientController {

    private final NetworkInputBoundary networkInputBoundary;

    public SetUsernameClientController(
            NetworkInputBoundary networkInputBoundary) {
        this.networkInputBoundary = networkInputBoundary;
    }

    public void execute(String username) {
        SetUsernameInputData message =
                new SetUsernameInputData(username);

        networkInputBoundary.sendMessage(
                MessageType.SET_USERNAME, message);
    }
}
