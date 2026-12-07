package interface_adapters.regular_end_game;

import interface_adapters.end_game.ScoreboardRow;

import java.util.ArrayList;

/**
 * What the results screen displays once the game has finished.
 */
public class RegularEndGameState {

    private ArrayList<ScoreboardRow> rows = new ArrayList<>();
    private ArrayList<String> winnerNames = new ArrayList<>();
    private long timePlayed;
    private String errorMessage;

    public ArrayList<ScoreboardRow> getRows() {
        return rows;
    }

    public void setRows(ArrayList<ScoreboardRow> rows) {
        this.rows = rows;
    }

    public ArrayList<String> getWinnerNames() {
        return winnerNames;
    }

    public void setWinnerNames(ArrayList<String> winnerNames) {
        this.winnerNames = winnerNames;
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
}
