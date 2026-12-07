package interface_adapters.end_game;

import use_case.regular_end_game.PlayerResult;

import java.util.ArrayList;
import java.util.Comparator;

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

    public static ArrayList<ScoreboardRow> ranked(ArrayList<PlayerResult> results) {
        ArrayList<PlayerResult> sorted = new ArrayList<>(results);
        sorted.sort(Comparator.comparingInt(PlayerResult::score).reversed());

        ArrayList<ScoreboardRow> rows = new ArrayList<>();
        for (int i = 0; i < sorted.size(); i++) {
            PlayerResult result = sorted.get(i);
            int rank = (i > 0 && result.score() == sorted.get(i - 1).score())
                    ? rows.get(i - 1).rank()
                    : i + 1;
            rows.add(new ScoreboardRow(rank, result.username(), result.score(), formatTime(result.bestTime())));
        }
        return rows;
    }
}
