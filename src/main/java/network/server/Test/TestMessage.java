package network.server.Test;

import network.messages.NetworkMessage;

public record TestMessage(String body) implements NetworkMessage {
}
