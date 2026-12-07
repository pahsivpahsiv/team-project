package use_case.start_game;

import entity.Card;
import entity.GameState;
import network.messages.MessageType;
import network.server.outputs.ServerOutputBoundary;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.stream.IntStream;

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
        gameState.startClock(System.nanoTime());

        LinkedHashMap<Integer, int[]> cardMap =
                new LinkedHashMap<>();
        ArrayList<Integer> cards = new ArrayList<>();
        Integer[] order = Arrays.stream(IntStream.range(1, 81 + 1).toArray()).boxed().toArray(Integer[]::new);
        Collections.addAll(cards, order);
        for (Card card : gameState.getCardStuff().getCards(cards)) {
            cardMap.put(card.getId(),
                    card.getCharacteristics().clone());
            System.out.println("ID: "+ card.getId());
            System.out.println(Arrays.toString(card.getCharacteristics().clone()));
        }

        StartGameOutputData outputData =
                new StartGameOutputData(
                        gameState.getMode(),
                        gameState.getPlayerMode(),
                        gameState.getStatus(),
                        gameState.getTime(),
                        cardMap,
                        gameState.getCardStuff().getField()
                );

        startGamePresenter.prepareSuccessView(
                MessageType.START_GAME_RETURN, outputData);
    }
}