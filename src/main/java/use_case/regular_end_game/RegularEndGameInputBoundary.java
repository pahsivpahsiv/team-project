package use_case.regular_end_game;

public interface RegularEndGameInputBoundary {

    /**
     * Ends the game normally; normally means that the deck is empty and no set is left on the field.
     */
    void execute();
}
