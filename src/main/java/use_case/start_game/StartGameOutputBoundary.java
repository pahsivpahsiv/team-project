package use_case.start_game;

public interface StartGameOutputBoundary {

    void prepareSuccessView(StartGameOutputData outputData);

    void prepareFailView(String errorMessage);
}