package interface_adapters.meow_facts;

import use_case.meow_facts.MeowFactsOutputBoundary;
import use_case.meow_facts.MeowFactsOutputData;

public class MeowFactsPresenter implements MeowFactsOutputBoundary {
    @Override
    public void prepareSuccessView(MeowFactsOutputData outputData) {

    }

    @Override
    public void prepareFailView(String message) {

    }
}
