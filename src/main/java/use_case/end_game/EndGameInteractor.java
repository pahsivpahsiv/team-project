package use_case.end_game;

import entity.GameState;
import entity.Player;
import network.messages.message_types.MessageType;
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
    public void execute(int id) {
        if (gameState.getStatus() == GameState.GameStatus.ENDED) {
            endGamePresenter.prepareFailView("The game has already ended.");
            return;
        }

        gameState.setStatus(GameState.GameStatus.ENDED);
        Player player = gameState.getPlayer(id);

        EndGameOutputData outputData = new EndGameOutputData(
                player.getId(),
                player.getScore(),
                gameState.getTime());

        endGamePresenter.prepareSuccessView(MessageType.EARLY_END_GAME_RETURN, outputData);
    }
}
