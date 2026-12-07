package network.server.outputs;

import network.shared.SocketBroadcaster;

import java.io.IOException;
import java.net.Socket;

/**
 * Implements SocketBroadcaster. Sends messages to client.
 * Needs to send a handshake when initialized.
 */
public class ServerSocketBroadcaster extends SocketBroadcaster {
    public ServerSocketBroadcaster(Socket socket) throws IOException {
        super(socket);
    }
}
