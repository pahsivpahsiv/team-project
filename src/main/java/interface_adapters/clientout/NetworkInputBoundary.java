package interface_adapters.clientout;

import network.messages.NetworkMessage;
import network.messages.MessageType;

/**
 * Client-side entry point for speaking to the network. Called by controllers.
 */
public interface NetworkInputBoundary {
    void sendMessage(MessageType type, NetworkMessage message);
}
