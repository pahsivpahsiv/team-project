package interface_adapters.regular_end_game;

import use_case.regular_end_game.PlayerResult;

import java.util.ArrayList;

/**
 * What the results screen displays once the game has finished.
 */
public class RegularEndGameState {

    private ArrayList<PlayerResult> results = new ArrayList<>();
    private ArrayList<Integer> winnerIds = new ArrayList<>();
    private long timePlayed;
    private String errorMessage;

    public ArrayList<PlayerResult> getResults() {
        return results;
    }

    public void setResults(ArrayList<PlayerResult> results) {
        this.results = results;
    }

    public ArrayList<Integer> getWinnerIds() {
        return winnerIds;
    }

    public void setWinnerIds(ArrayList<Integer> winnerIds) {
        this.winnerIds = winnerIds;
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
