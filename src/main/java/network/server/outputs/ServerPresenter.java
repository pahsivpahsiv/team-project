package network.server.outputs;

import network.messages.NetworkMessage;
import network.messages.NetworkRequest;
import network.messages.message_types.MessageType;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;

/**
 * Point of entry to Server Outputs.
 * Should be called by Server-side Presenters.
 */
public class ServerPresenter implements ServerOutputBoundary {
    private final Map<Integer,ServerSocketBroadcaster> playerList;
    private final ObjectMapper mapper;
    public ServerPresenter() {
        this.playerList = new HashMap<>();
        this.mapper = new ObjectMapper();
    }

    /**
     * Adds a player's connection.
     * IF THIS METHOD NEEDS TO BE ACCESSED ON A SEPARATE THREAD, A CONCURRENCY MAP IS NEEDED.
     * @param playerId
     * @param socket
     * @return 0 means success, -1 means key already exists
     * @throws IOException
     */
    public int addPlayer(int playerId, Socket socket) throws IOException {
        if (playerList.containsKey(playerId)) {
            return -1;
            // TODO: Handle the case where key already exists?
        } else {
            playerList.put(playerId, new ServerSocketBroadcaster(socket));
            System.out.println("(Server Presenter) Player added. ID: " + playerId);
            return 0;
        }
    }
    @Override
    public void prepareSuccessView(MessageType type, NetworkMessage message) {
        NetworkRequest request = compose(type, message);
        broadcast(request);
    }
    @Override
    public void prepareFailView(String errorMessage) {
        // TODO: Figure out failure
        //NetworkRequest request = compose(type, message);
        //broadcast(request);
    }
    private NetworkRequest compose(MessageType type, NetworkMessage message){
        JsonNode data = mapper.valueToTree(message);
        long time = System.nanoTime();
        return new NetworkRequest(time,type,data);
    }
    private void broadcast(NetworkRequest request){
        for (ServerSocketBroadcaster broadcaster : playerList.values()) {
            System.out.println("(Server Presenter) Broadcasting to player: " + broadcaster.toString());
            broadcaster.send(request);
        }
    }
}
