package interface_adapters.meow_facts;

import use_case.meow_facts.MeowFactsOutputBoundary;
import use_case.meow_facts.MeowFactsOutputData;

/**
 * The client-side presenter for the Meow Facts use case.
 */
public class MeowFactsPresenter implements MeowFactsOutputBoundary {

    public static final String FALLBACK_FACT = "Cat facts loading...";

    private final MeowFactsViewModel meowFactsViewModel;

    public MeowFactsPresenter(MeowFactsViewModel meowFactsViewModel) {
        this.meowFactsViewModel = meowFactsViewModel;
    }

    @Override
    public void prepareSuccessView(MeowFactsOutputData outputData) {
        MeowFactsState state = meowFactsViewModel.getState();
        state.setFact(outputData.body());
        state.setErrorMessage(null);
        meowFactsViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String message) {
        MeowFactsState state = meowFactsViewModel.getState();
        // An old fact should still be displayed, only replace it if there isn't one.
        if (state.getFact().isEmpty()) {
            state.setFact(FALLBACK_FACT);
        }
        state.setErrorMessage(message);
        meowFactsViewModel.notifyStateChanged();
    }
}
