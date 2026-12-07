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
     * @param request the incoming request
     * @param playerId id of the player it came from
     * @return a GameCommand
     */
    public GameCommand convert(NetworkRequest request, int playerId){
        NetworkMessage data = decoder.decode(request);
        // changed because it was causing problems, apparently this is the solution?
        Function<NetworkMessage, Runnable> executor = executors.get(request.type());
        if (executor == null) {
            System.out.println("(CommandFactory) No handler for " + request.type() + ", ignoring it.");
            return new GameCommand(() -> { }, playerId, request.timestamp(), 0, request.type());
        }
        Runnable runnable = executor.apply(data);
        // default delay is currently 5000, can be changed as needed or taken as input
        return new GameCommand(runnable, playerId, request.timestamp(), 200, request.type());
    }
}
