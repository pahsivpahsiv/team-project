package use_case.regular_end_game;

public interface RegularEndGameOutputBoundary {

    /**
     * Prepares the results screen once the game has finished.
     */
    void prepareSuccessView(RegularEndGameOutputData outputData);

    void prepareFailView(String message);
}
