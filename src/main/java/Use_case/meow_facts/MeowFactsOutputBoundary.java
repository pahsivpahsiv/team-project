package use_case.meow_facts;

import use_case.no_sets.SetsOutputData;

public interface MeowFactsOutputBoundary {
    /**
     * Passes the output of the use case to the presenter.
     * @param outputData the output to pass on.
     */
    void prepareSuccessView(MeowFactsOutputData outputData);

    /**
     * Passes the fail message of the use case to the presenter.
     * @param message the output to pass on.
     */
    void prepareFailView(String message);
}
