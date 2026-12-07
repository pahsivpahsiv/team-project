package use_case.pause_game;

import entity.GameState;
import network.messages.MessageType;
import network.server.outputs.ServerOutputBoundary;

public class PauseGameInteractor implements PauseGameInputBoundary {

    private final GameState gameState;
    private final ServerOutputBoundary pauseGamePresenter;

    public PauseGameInteractor(
            ServerOutputBoundary pauseGamePresenter,
            GameState gameState) {
        this.pauseGamePresenter = pauseGamePresenter;
        this.gameState = gameState;
    }

    @Override
    public void execute(PauseGameInputData inputData) {
        if (inputData == null || inputData.action() == null) {
            pauseGamePresenter.prepareFailView("Invalid game action.");
            return;
        }

        switch (inputData.action()) {
            case PAUSE -> pause();
            case RESUME -> resume();
        }
    }

    private void pause() {
        if (gameState.getStatus() == GameState.GameStatus.ENDED) {
            pauseGamePresenter.prepareFailView(
                    "Cannot pause a game that has ended.");
            return;
        }

        if (gameState.getStatus() == GameState.GameStatus.PAUSED) {
            pauseGamePresenter.prepareFailView(
                    "The game is already paused.");
            return;
        }

        gameState.setStatus(GameState.GameStatus.PAUSED);
        gameState.pauseClock(System.nanoTime());

        PauseGameOutputData outputData =
                new PauseGameOutputData(gameState.getStatus());

        pauseGamePresenter.prepareSuccessView(
                MessageType.PAUSE_GAME_RETURN, outputData);
    }

    private void resume() {
        if (gameState.getStatus() == GameState.GameStatus.ENDED) {
            pauseGamePresenter.prepareFailView(
                    "Cannot resume a game that has ended.");
            return;
        }

        if (gameState.getStatus() == GameState.GameStatus.PLAYING) {
            pauseGamePresenter.prepareFailView(
                    "The game is already playing.");
            return;
        }

        gameState.setStatus(GameState.GameStatus.PLAYING);
        gameState.resumeClock(System.nanoTime());

        PauseGameOutputData outputData =
                new PauseGameOutputData(gameState.getStatus());

        pauseGamePresenter.prepareSuccessView(
                MessageType.PAUSE_GAME_RETURN, outputData);
    }
}