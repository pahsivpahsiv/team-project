package network.server.outputs;

import network.messages.NetworkMessage;
import network.messages.MessageType;

import java.io.IOException;
import java.net.Socket;

/**
 */
public interface ServerOutputBoundary {
    void prepareSuccessView(MessageType type, NetworkMessage message);
    void prepareFailView(String errorMessage);
}
