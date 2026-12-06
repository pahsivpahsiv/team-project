package use_case.start_game;

import entity.GameState;
import network.messages.NetworkMessage;

public record StartGameInputData(
        GameState.GameMode mode
) implements NetworkMessage {
}
