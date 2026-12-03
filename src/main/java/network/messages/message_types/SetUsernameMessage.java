package network.messages.message_types;

import network.messages.NetworkMessage;

public record SetUsernameMessage (String username) implements NetworkMessage {
}
