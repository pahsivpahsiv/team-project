package use_case.start_game;

import entity.CardStuff;
import entity.GameState;
import entity.Player;

import java.util.HashSet;
import java.util.Set;

public class StartGameInteractor
        implements StartGameInputBoundary {

    private final StartGameOutputBoundary startGamePresenter;
    private final StartGameGameStateAccessInterface gameStateAccess;

    public StartGameInteractor(
            StartGameOutputBoundary startGamePresenter,
            StartGameGameStateAccessInterface gameStateAccess) {

        this.startGamePresenter = startGamePresenter;
        this.gameStateAccess = gameStateAccess;
    }

    /**
     * TODO: I don't think InputData should have a list of players. I think that's the interactor's job.
     * @param inputData
     */
    @Override
    public void execute(StartGameInputData inputData) {

        if (inputData == null || inputData.getMode() == null) {
            startGamePresenter.prepareFailView(
                    "Please select a game mode.");
            return;
        }

        Player[] players = inputData.getPlayers();

        if (players == null || players.length == 0) {
            startGamePresenter.prepareFailView(
                    "At least one player is required.");
            return;
        }

        Set<Integer> playerIds = new HashSet<>();

        for (Player player : players) {
            if (player == null) {
                startGamePresenter.prepareFailView(
                        "Invalid player.");
                return;
            }

            if (!playerIds.add(player.getId())) {
                startGamePresenter.prepareFailView(
                        "Players cannot have duplicate IDs.");
                return;
            }
        }

        CardStuff cardStuff = new CardStuff();

        GameState gameState = new GameState(
                cardStuff,
                inputData.getMode(),
                players
        );

        for (Player player : players) {
            player.resetScore();
        }

        gameStateAccess.setGameState(gameState);

        StartGameOutputData outputData =
                new StartGameOutputData(
                        gameState.getMode(),
                        gameState.getStatus(),
                        gameState.getTime(),
                        cardStuff.getField()
                );

        startGamePresenter.prepareSuccessView(outputData);
    }
}