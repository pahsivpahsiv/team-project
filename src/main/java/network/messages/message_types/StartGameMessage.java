package network.messages.message_types;

import network.messages.ClientMessage;

public record StartGameMessage(
        int gameMode,
        int hostId
) implements ClientMessage {}
