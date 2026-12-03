package use_case.end_game;

import network.messages.InputMessage;
import network.messages.OutputMessage;

/**
 * Output data for the End Game use case
 */
public record EndGameOutputData(int id, int score, long timePlayed) implements OutputMessage {
}
