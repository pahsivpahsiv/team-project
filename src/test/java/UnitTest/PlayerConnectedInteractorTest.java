package UnitTest;

import entity.CardStuff;
import entity.GameState;
import entity.Player;
import network.messages.MessageType;
import network.messages.NetworkMessage;
import network.server.outputs.ServerOutputBoundary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import use_case.player_connected.PlayerConnectedInputData;
import use_case.player_connected.PlayerConnectedInteractor;
import use_case.player_connected.PlayerConnectedOutputData;
import use_case.regular_end_game.PlayerResult;
import use_case.regular_end_game.RegularEndGameInteractor;
import use_case.regular_end_game.RegularEndGameOutputData;

import java.net.Socket;
import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PlayerConnectedInteractorTest {

    private GameState gameState;
    private CardStuff cardStuff;
    private Player alice;
    private Player bob;
    private TestPresenter presenter;

    @BeforeEach
    void setUp() {
        cardStuff = new CardStuff();
        gameState = new GameState(cardStuff, GameState.GameMode.SET, new Player[] {alice, bob});
        presenter = new TestPresenter();
    }

    @Test
    void testPlayerConnected() {
        PlayerConnectedInteractor interactor =
                new PlayerConnectedInteractor(presenter, gameState);

        interactor.execute(new PlayerConnectedInputData("Bob"));

        assertNull(presenter.errorMessage);
        assertNotNull(presenter.outputData);
        assertNotEquals(0, presenter.outputData.playerId());
        assertEquals("Bob", gameState.getPlayer(presenter.outputData.playerId()).getUsername());
        assertEquals(MessageType.PLAYER_CONNECTED_RETURN, presenter.type);
    }

    /**
     * Fake presenter used to capture the interactor's output.
     */
    private static class TestPresenter implements ServerOutputBoundary {

        private MessageType type;
        private PlayerConnectedOutputData outputData;
        private String errorMessage;

        @Override
        public void prepareSuccessView(MessageType type, NetworkMessage outputData) {
            this.type = type;
            this.outputData = (PlayerConnectedOutputData) outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }

        @Override
        public int addPlayer(int playerId, Socket socket) {
            return 0;
        }
    }
}
