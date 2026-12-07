package network.server.inputs;

import network.messages.NetworkRequest;
import network.shared.GameQueue;
import network.shared.SocketReceiver;
import tools.jackson.databind.ObjectMapper;
import use_case.player_connected.PlayerConnectedInputData;
import use_case.player_disconnected.PlayerDisconnectedInputData;

import java.io.IOException;
import java.net.Socket;

import static network.messages.MessageType.PLAYER_CONNECTED;
import static network.messages.MessageType.PLAYER_DISCONNECTED;

/**
 * Implements SocketReceiver.
 * A *Runnable* that receives messages from client and passes them to GameQueue.
 */
public class ServerSocketReceiver extends SocketReceiver {
    private final int playerId;
    private final GameQueue queue;
    private final ObjectMapper mapper;
    public ServerSocketReceiver(Socket socket, GameQueue queue, int playerId) throws IOException {
        super(socket);
        this.mapper = new ObjectMapper();
        this.queue = queue;
        this.playerId = playerId;
    }
    @Override
    protected void send(String message){
        NetworkRequest request = mapper.readValue(message, NetworkRequest.class);
        queue.incomingMessage(request, playerId);
    }

    /**
     * Creates a connected request upon receiving a handshake from client.
     * @param message
     */
    @Override
    protected void handshake(String message) {
        NetworkRequest request = new NetworkRequest(
                0L,
                PLAYER_CONNECTED,
                mapper.valueToTree(new PlayerConnectedInputData(message, playerId)));
        queue.incomingMessage(request, playerId);
    }

    @Override
    protected void disconnected() {
        NetworkRequest request = new NetworkRequest(
                0L,
                PLAYER_DISCONNECTED,
                mapper.valueToTree(new PlayerDisconnectedInputData(playerId)));
        queue.incomingMessage(request, playerId);
    }
}
