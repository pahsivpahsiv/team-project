package interface_adapters.set_check;

import java.util.ArrayList;

public class SetCheckState {

    private int playerId;
    private String username = "";
    private int score;
    private ArrayList<Integer> newCards;
    private ArrayList<Integer> field;
    private String errorMessage;

    public int getPlayerId() {
        return playerId;
    }

    public void setPlayerId(int playerId) {
        this.playerId = playerId;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public ArrayList<Integer> getNewCards() {
        return newCards;
    }

    public void setNewCards(ArrayList<Integer> newCards) {
        this.newCards = newCards;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public ArrayList<Integer> getField() {
        return field;
    }

    public void setField(ArrayList<Integer> field) {
        this.field = field;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
