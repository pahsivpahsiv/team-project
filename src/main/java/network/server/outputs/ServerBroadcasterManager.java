package network.server.outputs;

import network.messages.ErrorMessage;
import network.messages.MessageType;
import network.messages.NetworkMessage;
import network.messages.NetworkRequest;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ServerBroadcasterManager {
    // must be concurrent to maintain thread safety
    private final ConcurrentHashMap<Integer,ServerSocketBroadcaster> playerList = new ConcurrentHashMap<>();
    private final ObjectMapper mapper;

    private MessageType currentMessageType;

    public ServerBroadcasterManager() {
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
            System.out.println("(Server Presenter) Player ID already exists.");
            return -1;
        } else {
            ServerSocketBroadcaster broadcaster = new ServerSocketBroadcaster(socket);
            playerList.put(playerId, broadcaster);
            broadcaster.send(String.valueOf(playerId)); // this is used by ClientSocketReceiver
            System.out.println("(Server Presenter) Player added. ID: " + playerId);
            return 0;
        }
    }

    /**
     * Removes a player's connection.
     * @param playerId
     */
    public void removePlayer(int playerId) {
        playerList.remove(playerId);
        System.out.println("(Server Presenter) Player removed. ID: " + playerId);
    }

    /**
     * A simple way to reduce the amount that network stuff creeps into business logic code.
     * @param type
     */
    public void setCurrentMessageType(MessageType type){
        this.currentMessageType = type;
    }
    public void prepareSuccessView(MessageType type, NetworkMessage message) {
        NetworkRequest request = compose(type, message);
        broadcast(request);
    }
    public void prepareFailView(String errorMessage) {
        ErrorMessage message = new ErrorMessage(currentMessageType, errorMessage);
        NetworkRequest request = compose(MessageType.FAILED, message);
        broadcast(request);
    }
    private NetworkRequest compose(MessageType type, NetworkMessage message){
        JsonNode data = mapper.valueToTree(message);
        long time = System.currentTimeMillis(); // changed to millis from nanos for parity
        return new NetworkRequest(time,type,data);
    }
    private void broadcast(NetworkRequest request){
        for (ServerSocketBroadcaster broadcaster : playerList.values()) {
            System.out.println("(Server Presenter) Broadcasting to player: " + broadcaster.toString());
            broadcaster.send(request);
        }
    }
}
