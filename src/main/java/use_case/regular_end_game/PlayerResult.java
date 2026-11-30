package use_case.regular_end_game;

// One player's results

public class PlayerResult {

    private final int id;
    private final String username;
    private final int score;
    private final long bestTime;

    public PlayerResult(int id, String username, int score, long bestTime) {
        this.id = id;
        this.username = username;
        this.score = score;
        this.bestTime = bestTime;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public int getScore() {
        return score;
    }

    public long getBestTime() {
        return bestTime;
    }
}
