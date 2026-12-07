package use_case.end_game;

import network.messages.NetworkMessage;
import use_case.regular_end_game.PlayerResult;

import java.util.ArrayList;

/**
 * Output data for the End Game use case
 */
public record EndGameOutputData(int id, String username, int score, long timePlayed,
                                ArrayList<PlayerResult> results) implements NetworkMessage {}