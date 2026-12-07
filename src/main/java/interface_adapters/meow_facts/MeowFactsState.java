package interface_adapters.meow_facts;

/**
 * The cat fact displayed while players wait in the lobby.
 */
public class MeowFactsState {

    private String fact = "";
    private String errorMessage;

    public String getFact() {
        return fact;
    }

    public void setFact(String fact) {
        this.fact = fact;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
