package network.messages.message_types;

import network.messages.NetworkMessage;

import java.util.ArrayList;

public record SetCheckMessage(
        ArrayList<Integer> cardIds,
        int playerId,
        String errorMessage,
        int score,
        ArrayList<Integer> field
) implements NetworkMessage {}
