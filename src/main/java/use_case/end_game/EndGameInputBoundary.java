package use_case.end_game;

/**
 * Input boundary for the End Game use case.
 */
public interface EndGameInputBoundary {

    /**
     * Ends the game early for the player in the input data.
     */
    void execute(EndGameInputData inputData);
}
