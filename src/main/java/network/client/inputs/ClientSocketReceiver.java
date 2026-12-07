package network.client.inputs;

import network.messages.NetworkRequest;
import network.shared.GameQueue;
import network.shared.SocketReceiver;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.Socket;

/**
 * Client-side network receiver.
 */
public class ClientSocketReceiver extends SocketReceiver {
    private final GameQueue destination;
    private final ObjectMapper mapper;
    public ClientSocketReceiver(Socket socket, GameQueue destination) throws IOException {
        super(socket);
        this.destination = destination;
        this.mapper = new ObjectMapper();
    }

    @Override
    protected void send(String message) {
        NetworkRequest request = mapper.readValue(message, NetworkRequest.class);
        destination.incomingMessage(request,0);
    }

    @Override
    protected void handshake(String message) {
        // Currently no use.
    }
}
