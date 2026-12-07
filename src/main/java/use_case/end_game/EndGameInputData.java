package use_case.end_game;

import network.messages.NetworkMessage;

/**
 * Input data for the End Game use case: the id of the player who ended the game early.
 * Sent from the client to the server, so it implements NetworkMessage.
 */
public record EndGameInputData(int id) implements NetworkMessage {
}
