package network.messages.message_types;

import network.messages.InputMessage;

public record SetUsernameMessage (String username) implements InputMessage {
}
