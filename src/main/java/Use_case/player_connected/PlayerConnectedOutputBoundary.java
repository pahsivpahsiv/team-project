package use_case.player_connected;

import use_case.meow_facts.MeowFactsOutputData;

public interface PlayerConnectedOutputBoundary {
    /**
     * Passes the output of the use case to the presenter.
     * @param outputData the output to pass on.
     */
    void prepareSuccessView(PlayerConnectedOutputData outputData);

    /**
     * Passes the fail message of the use case to the presenter.
     * @param message the output to pass on.
     */
    void prepareFailView(String message);
}
