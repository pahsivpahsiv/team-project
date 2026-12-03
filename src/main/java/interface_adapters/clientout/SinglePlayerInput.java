package interface_adapters.clientout;

import network.messages.NetworkMessage;
import network.messages.message_types.MessageType;

public class SinglePlayerInput implements NetworkInputBoundary {
    private final SinglePlayerQueue target;
    public SinglePlayerInput(SinglePlayerQueue target){
        this.target = target;
    }
    @Override
    public void sendMessage(MessageType type, NetworkMessage message) {
        target.incomingMessage(new SinglePlayerMessage(type, message));
    }
}
