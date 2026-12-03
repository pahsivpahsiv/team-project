package network.server.Test;

import network.messages.InputMessage;

public record TestMessage(String body) implements InputMessage {
}
