package use_case.start_game;

import entity.Card;
import entity.GameState;
import network.messages.MessageType;
import network.server.outputs.ServerOutputBoundary;

import java.util.LinkedHashMap;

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

        LinkedHashMap<Integer, int[]> field =
                new LinkedHashMap<>();

        for (Card card : gameState.getCardStuff().getCards(
                gameState.getCardStuff().getField())) {

            field.put(card.getId(),
                    card.getCharacteristics().clone());
        }

        StartGameOutputData outputData =
                new StartGameOutputData(
                        gameState.getMode(),
                        gameState.getPlayerMode(),
                        gameState.getStatus(),
                        gameState.getTime(),
                        field
                );

        startGamePresenter.prepareSuccessView(
                MessageType.START_GAME_RETURN, outputData);
    }
}