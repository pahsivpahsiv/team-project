package use_case.player_disconnected;

public interface PlayerDisconnectedOutputBoundary {
    void prepareSuccessView(PlayerDisconnectedOutputData outputData);

    void prepareFailView(String message);
}
