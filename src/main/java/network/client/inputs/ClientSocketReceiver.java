package network.client.inputs;

import network.messages.NetworkRequest;
import network.shared.GameQueue;
import network.shared.SocketReceiver;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.Socket;
import java.util.function.Consumer;

/**
 * Client-side network receiver.
 */
public class ClientSocketReceiver extends SocketReceiver {
    private final GameQueue destination;
    private final ObjectMapper mapper;
    private final Consumer<Integer> onPlayerId;
    private final Runnable onDisconnect;
    public ClientSocketReceiver(Socket socket, GameQueue destination) throws IOException {
        this(socket, destination, id -> { }, () -> { });
    }

    /**
     * @param onPlayerId called with the id the server gave this player, from the handshake
     * @param onDisconnect callback when the connection closes
     */
    public ClientSocketReceiver(Socket socket, GameQueue destination, Consumer<Integer> onPlayerId,
                                Runnable onDisconnect) throws IOException {
        super(socket);
        this.destination = destination;
        this.mapper = new ObjectMapper();
        this.onPlayerId = onPlayerId;
        this.onDisconnect = onDisconnect;
    }

    @Override
    protected void send(String message) {
        NetworkRequest request = mapper.readValue(message, NetworkRequest.class);
        destination.incomingMessage(request,0);
    }

    @Override
    protected void handshake(String message) {
        // refer to ServerBroadcasterManager.addPlayer for why we can get the player ID from this
        try {
            onPlayerId.accept(Integer.parseInt(message.trim()));
        } catch (NumberFormatException | NullPointerException e) {
            System.out.println("(ClientSocketReceiver) Unexpected handshake: " + message);
        }
    }

    @Override
    protected void disconnected() {
        onDisconnect.run();
    }
}
