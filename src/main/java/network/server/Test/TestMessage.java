package network.server.Test;

import network.messages.ClientMessage;

public record TestMessage(String body) implements ClientMessage {
}
