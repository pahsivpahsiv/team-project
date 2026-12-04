package network.shared;

import network.messages.NetworkMessage;
import network.messages.NetworkRequest;
import network.messages.NetworkRequestDecoder;
import network.messages.MessageType;

import java.util.Map;
import java.util.function.Function;

/**
 * Creates GameCommand from NetworkRequest. Usually called by GameQueue.
 */
public class CommandFactory {
    private final Map<MessageType, Function<NetworkMessage, Runnable>> executors;
    private final NetworkRequestDecoder decoder;

    /**
     * See ClientMainTemp and ServerMainTemp for an example of how to populate this map.
     * @param executors Map from message type to a Function.
     */
    public CommandFactory(Map<MessageType, Function<NetworkMessage, Runnable>> executors) {
        this.decoder = new NetworkRequestDecoder();
        this.executors = executors;
    }

    /**
     * Converts NetworkRequest to a GameCommand. Consider setting delay rather than timestamp.
     * @param request
     * @param playerId
     * @return
     */
    public GameCommand convert(NetworkRequest request, int playerId){
        NetworkMessage data = decoder.decode(request);
        Runnable runnable = executors.get(request.type()).apply(data);
        return new GameCommand(runnable, data, playerId, request.timestamp());
    }


}
