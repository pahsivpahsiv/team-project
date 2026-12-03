package interface_adapters.player_connected;

import network.server.outputs.ServerOutputBoundary;
import network.server.outputs.ServerPresenter;
import use_case.meow_facts.MeowFactsOutputBoundary;
import use_case.meow_facts.MeowFactsOutputData;
import use_case.player_connected.PlayerConnectedOutputBoundary;
import use_case.player_connected.PlayerConnectedOutputData;

import java.io.IOException;

public class PlayerConnectedPresenter implements PlayerConnectedOutputBoundary {

    private final ServerOutputBoundary output;

    public PlayerConnectedPresenter(ServerOutputBoundary output){
        this.output = output;
    }
    @Override
    public void prepareSuccessView(PlayerConnectedOutputData outputData) {
        try {
            output.addPlayer(outputData.playerId(),outputData.socket());
        } catch (IOException e) {
            // No clue what to do here. Maybe this exception should be caught in ServerPresenter instead.
            // TODO: Catch this exception properly.
            throw new RuntimeException(e);
        }
    }

    @Override
    public void prepareFailView(String message) {

    }
}
