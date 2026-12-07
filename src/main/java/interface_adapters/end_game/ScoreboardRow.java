package interface_adapters.end_game;

/**
 * One row of the end-of-game scoreboard; also used by regular_end_game
 *
 * @param rank place on the scoreboard, starting at 1; tied players share a rank
 * @param name the player's username
 * @param score how many sets the player found
 * @param bestTime the player's best time as text, or a dash if they don't have one
 */
public record ScoreboardRow(int rank, String name, int score, String bestTime) {
    public static String formatTime(long millis) {
        if (millis < 0) {
            return "—";
        }
        long seconds = millis / 1000;
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }
}
