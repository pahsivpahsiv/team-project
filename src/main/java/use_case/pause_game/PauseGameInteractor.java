package use_case.pause_game;

import entity.GameState;

public class PauseGameInteractor implements PauseGameInputBoundary {

    private final GameState gameState;
    private final PauseGameOutputBoundary pauseGamePresenter;

    public PauseGameInteractor(
            PauseGameOutputBoundary pauseGamePresenter,
            GameState gameState) {
        this.pauseGamePresenter = pauseGamePresenter;
        this.gameState = gameState;
    }

    @Override
    public void execute(PauseGameInputData inputData) {
        if (inputData == null || inputData.getAction() == null) {
            pauseGamePresenter.prepareFailView("Invalid game action.");
            return;
        }

        switch (inputData.getAction()) {
            case PAUSE:
                pause();
                break;
            case RESUME:
                resume();
                break;
        }
    }

    private void pause() {
        if (gameState.getStatus() == GameState.GameStatus.ENDED) {
            pauseGamePresenter.prepareFailView(
                    "Cannot pause a game that has ended."
            );
            return;
        }

        if (gameState.getStatus() == GameState.GameStatus.PAUSED) {
            pauseGamePresenter.prepareFailView(
                    "The game is already paused."
            );
            return;
        }

        gameState.setStatus(GameState.GameStatus.PAUSED);

        PauseGameOutputData outputData =
                new PauseGameOutputData(gameState.getStatus());

        pauseGamePresenter.prepareSuccessView(outputData);
    }

    private void resume() {
        if (gameState.getStatus() == GameState.GameStatus.ENDED) {
            pauseGamePresenter.prepareFailView(
                    "Cannot resume a game that has ended."
            );
            return;
        }

        if (gameState.getStatus() == GameState.GameStatus.PLAYING) {
            pauseGamePresenter.prepareFailView(
                    "The game is already playing."
            );
            return;
        }

        gameState.setStatus(GameState.GameStatus.PLAYING);

        PauseGameOutputData outputData =
                new PauseGameOutputData(gameState.getStatus());

        pauseGamePresenter.prepareSuccessView(outputData);
    }
}