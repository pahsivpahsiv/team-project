package network.client.inputs;

import network.shared.GameQueue;
import network.shared.SocketReceiver;

import java.io.IOException;
import java.net.Socket;

/**
 * Client-side network receiver.
 */
public class ClientSocketReceiver extends SocketReceiver {
    private final GameQueue destination;
    public ClientSocketReceiver(Socket socket, GameQueue destination) throws IOException {
        super(socket);
        this.destination = destination;
    }

    @Override
    protected void send(String message) {
        destination.incomingMessage(message,0);
    }
}
