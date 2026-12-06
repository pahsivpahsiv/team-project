package use_case.regular_end_game;

/**
 * One player's results at the end of the game.
 */
public record PlayerResult(int id, String username, int score, long bestTime) {
}
