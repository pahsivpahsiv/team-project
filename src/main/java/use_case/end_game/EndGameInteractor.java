package use_case.end_game;

import entity.GameState;
import entity.Player;
import network.messages.MessageType;
import network.server.outputs.ServerOutputBoundary;

/**
 * Lets a player stop the current game early
 * and see their results.
 */
public class EndGameInteractor implements EndGameInputBoundary {

    private final ServerOutputBoundary endGamePresenter;
    private final GameState gameState;

    public EndGameInteractor(
            ServerOutputBoundary endGamePresenter,
            GameState gameState) {
        this.endGamePresenter = endGamePresenter;
        this.gameState = gameState;
    }

    @Override
    public void execute(EndGameInputData inputData) {
        if (gameState.getStatus() == GameState.GameStatus.ENDED) {
            endGamePresenter.prepareFailView("The game has already ended.");
            return;
        }

        // The id now arrives over the network, so check it before changing anything.
        Player player = gameState.getPlayer(inputData.id());
        if (player == null) {
            endGamePresenter.prepareFailView("Unknown player.");
            return;
        }

        gameState.setStatus(GameState.GameStatus.ENDED);
        gameState.stopClock(System.nanoTime());

        EndGameOutputData outputData = new EndGameOutputData(
                player.getId(),
                player.getUsername(),
                player.getScore(),
                gameState.getTime());

        endGamePresenter.prepareSuccessView(MessageType.EARLY_END_GAME_RETURN, outputData);
    }
}
