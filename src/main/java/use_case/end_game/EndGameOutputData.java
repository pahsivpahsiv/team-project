package use_case.end_game;

import network.messages.NetworkMessage;

/**
 * Output data for the End Game use case
 */
public record EndGameOutputData(int id, int score, long timePlayed) implements NetworkMessage {
}
