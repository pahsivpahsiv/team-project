package network.messages.message_types;

import network.messages.ClientMessage;

public record SetUsernameMessage (String username) implements ClientMessage{
}
