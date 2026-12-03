package use_case.pause_game;

public class PauseGameInputData {

    private final PauseGameAction action;

    public PauseGameInputData(PauseGameAction action) {
        this.action = action;
    }

    public PauseGameAction getAction() {
        return action;
    }
}