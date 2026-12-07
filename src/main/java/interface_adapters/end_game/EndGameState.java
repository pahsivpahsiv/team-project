package interface_adapters.end_game;

import java.util.ArrayList;

/**
 * What the results screen displays after the game is ended.
 */
public class EndGameState {

    private String username = "";
    private int score;
    private long timePlayed;
    private String errorMessage;
    private int id;
    private ArrayList<ScoreboardRow> rows = new ArrayList<>();

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public long getTimePlayed() {
        return timePlayed;
    }

    public void setTimePlayed(long timePlayed) {
        this.timePlayed = timePlayed;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public int getId() {
        return this.id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public ArrayList<ScoreboardRow> getRows() {
        return rows;
    }

    public void setRows(ArrayList<ScoreboardRow> rows) {
        this.rows = rows;
    }
}
