package network.messages.message_types;

import network.messages.InputMessage;

public record StartGameMessage(
        int gameMode,
        int hostId
) implements InputMessage {}
