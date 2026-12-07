package network.client.outputs;

import interface_adapters.clientout.NetworkInputBoundary;
import network.messages.NetworkMessage;
import network.messages.NetworkRequest;
import network.messages.MessageType;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * TODO: Check this works as intended. May need to update.
 */
public class ClientRequestComposer implements NetworkInputBoundary {

    private final ClientOutput broadcaster;
    private final int playerId;
    private final ObjectMapper mapper;
    public ClientRequestComposer(ClientOutput broadcaster, int playerId) {
        this.broadcaster = broadcaster;
        this.playerId = playerId;
        this.mapper = new ObjectMapper();
    }
    @Override
    public void sendMessage(MessageType type, NetworkMessage message){
        JsonNode data = mapper.valueToTree(message);
        long time = System.currentTimeMillis(); // changed to millis from nanos for parity
        NetworkRequest request = new NetworkRequest(time,type,data);
        System.out.println("(ClientRequestComposter) Message ready to send.");
        broadcaster.send(request);
    }
}
