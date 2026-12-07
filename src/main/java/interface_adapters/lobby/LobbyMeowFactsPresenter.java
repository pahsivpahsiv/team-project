package interface_adapters.lobby;

import use_case.meow_facts.MeowFactsOutputBoundary;
import use_case.meow_facts.MeowFactsOutputData;

import java.util.Random;

/**
 * Client-side presenter for the server's Meow Facts replies: shows the fact in the lobby.
 */
public class LobbyMeowFactsPresenter implements MeowFactsOutputBoundary {

    private final LobbyViewModel viewModel;

    public LobbyMeowFactsPresenter(LobbyViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(MeowFactsOutputData outputData) {
        LobbyState state = viewModel.getState();
        state.setMeowFact(outputData.body());
        state.setErrorMessage(null);
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String message) {
        LobbyState state = viewModel.getState();
        Random random = new Random(); // this is very important.
        state.setMeowFact("No cat facts. But here is a cat: " + (random.nextBoolean() ? "🐈‍⬛" : "🐈"));
        state.setErrorMessage(message);
        viewModel.notifyStateChanged();
    }
}
