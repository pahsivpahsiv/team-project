package network.messages.message_types;

import network.messages.NetworkMessage;

public record StartGameMessage(
        int gameMode,
        int hostId
) implements NetworkMessage {}
