package network.messages;

public record ErrorMessage(MessageType type, String message) implements NetworkMessage {
}
