package use_case.pause_game;

import network.messages.NetworkMessage;

/**
 * Input data for pausing or resuming the game.
 */
public record PauseGameInputData(
        PauseGameAction action
) implements NetworkMessage {
}