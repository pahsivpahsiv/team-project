package network.server.outputs;

import network.messages.InputMessage;
import network.messages.message_types.MessageType;

import java.io.IOException;
import java.net.Socket;

/**
 * Called by Server-side Presenters. Do we even need this?
 * TODO: Figure out what we need.
 */
public interface ServerOutputBoundary {
    void present(MessageType type, InputMessage message);
    int addPlayer(int playerId, Socket socket) throws IOException;
}
