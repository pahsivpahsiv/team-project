package interface_adapters.no_sets;

import java.util.ArrayList;

public class NoSetsState {

    private ArrayList<Integer> newCards;
    private ArrayList<Integer> field;
    private String errorMessage;

    public ArrayList<Integer> getNewCards() {
        return newCards;
    }

    public void setNewCards(ArrayList<Integer> newCards) {
        this.newCards = newCards;
    }

    public ArrayList<Integer> getField() {
        return field;
    }

    public void setField(ArrayList<Integer> field) {
        this.field = field;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
