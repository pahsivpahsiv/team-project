package network.messages.message_types;

import network.messages.ClientMessage;

import java.util.List;

public record SetCheckMessage(
        List<Integer> cardIds,
        List<Integer> fieldPositions
) implements ClientMessage {}
