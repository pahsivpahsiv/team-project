package network.messages;

import tools.jackson.databind.JsonNode;

import java.util.concurrent.Delayed;
import java.util.concurrent.TimeUnit;

/**
 * The main data structure being passed between the server and the client.
 * Gets converted to a JSON and back.
 * TODO: Check whether variable name length affects JSON efficiency.
 * @param timestamp
 * @param type Type of message (used to reconstruct data into a ClientMessage object).
 * @param data The JsonNode representation of a ClientMessage object.
 */
public record NetworkRequest(
        long timestamp,
        MessageType type,
        JsonNode data
) {
    /**
     * Returns the correct class type to convert its JSON node into.
     * @return Corresponding message type.
     */
    public Class<? extends NetworkMessage> getMessageType(){
        return type.getType();
    }
}
