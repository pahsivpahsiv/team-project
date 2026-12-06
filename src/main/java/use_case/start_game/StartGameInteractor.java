package use_case.start_game;

import entity.GameState;
import network.messages.MessageType;
import network.server.outputs.ServerOutputBoundary;

public class StartGameInteractor
        implements StartGameInputBoundary {

    private final ServerOutputBoundary startGamePresenter;
    private final GameState gameState;

    public StartGameInteractor(
            ServerOutputBoundary startGamePresenter,
            GameState gameState) {

        this.startGamePresenter = startGamePresenter;
        this.gameState = gameState;
    }

    @Override
    public void execute(StartGameInputData inputData) {

        if (inputData == null || inputData.mode() == null) {
            startGamePresenter.prepareFailView(
                    "Please select a game mode.");
            return;
        }

        gameState.setMode(inputData.mode());

        StartGameOutputData outputData =
                new StartGameOutputData(
                        gameState.getMode(),
                        gameState.getPlayerMode(),
                        gameState.getStatus(),
                        gameState.getTime(),
                        gameState.getCardStuff().getField()
                );

        startGamePresenter.prepareSuccessView(
                MessageType.START_GAME_RETURN, outputData);
    }
}
