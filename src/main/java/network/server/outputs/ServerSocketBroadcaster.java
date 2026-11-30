package network.server.outputs;

import network.shared.SocketBroadcaster;

import java.io.IOException;
import java.net.Socket;

/**
 * Implements SocketBroadcaster. Sends messages to client.
 * TODO: Implement this class.
 */
public class ServerSocketBroadcaster extends SocketBroadcaster {
    public ServerSocketBroadcaster(Socket socket) throws IOException {
        super(socket);
    }
}
