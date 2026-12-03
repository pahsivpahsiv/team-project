package network.messages.message_types;

import network.messages.InputMessage;

import java.util.List;

public record SetCheckMessage(
        List<Integer> cardIds,
        List<Integer> fieldPositions
) implements InputMessage {}
