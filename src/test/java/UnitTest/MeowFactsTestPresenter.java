package UnitTest;

import use_case.meow_facts.MeowFactsOutputBoundary;
import use_case.meow_facts.MeowFactsOutputData;

public class MeowFactsTestPresenter implements MeowFactsOutputBoundary {
    public MeowFactsOutputData outputData;
    public boolean successful;
    public boolean failed;
    @Override
    public void prepareSuccessView(MeowFactsOutputData outputData) {
        this.outputData = outputData;
        successful = true;
    }

    @Override
    public void prepareFailView(String message) {
        failed = true;
    }
}
