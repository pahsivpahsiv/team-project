
package interface_adapters.set_username;

import interface_adapters.clientout.NetworkInputBoundary;
import network.messages.message_types.MessageType;
import network.messages.message_types.SetUsernameMessage;

public class SetUsernameClientController {

    private final NetworkInputBoundary networkInputBoundary;

    public SetUsernameClientController(
            NetworkInputBoundary networkInputBoundary) {
        this.networkInputBoundary = networkInputBoundary;
    }

    public void execute(String username) {
        SetUsernameMessage message =
                new SetUsernameMessage(username);

        networkInputBoundary.sendMessage(
                MessageType.SET_USERNAME, message);
    }
}
