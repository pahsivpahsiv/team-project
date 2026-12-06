package UnitTest;

import entity.CardStuff;
import entity.GameState;
import entity.Player;
import network.messages.MessageType;
import network.messages.NetworkMessage;
import network.server.outputs.ServerOutputBoundary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.start_game.*;

import java.net.Socket;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class StartGameInteractorTest {

    private StartGameInteractor interactor;
    private FakePresenter presenter;
    private GameState gameState;
    private CardStuff cardStuff;
    private Player player;

    @BeforeEach
    void setUp() {
        presenter = new FakePresenter();
        player = new Player("Player1", 1);
        cardStuff = new CardStuff();

        gameState = new GameState(
                cardStuff,
                GameState.GameMode.SET,
                new Player[]{player});

        gameState.setPlayerMode(
                GameState.PlayerMode.SINGLE_PLAYER);

        interactor = new StartGameInteractor(
                presenter, gameState);
    }

    @Test
    void testStartNormalSet() {
        gameState.setMode(GameState.GameMode.ANTI_SET);
        assertSuccessfulMode(GameState.GameMode.SET);
    }

    @Test
    void testStartAntiSet() {
        assertSuccessfulMode(GameState.GameMode.ANTI_SET);
    }

    @Test
    void testStartGhostSet() {
        assertSuccessfulMode(GameState.GameMode.GHOST_SET);
    }

    @Test
    void testOverrideGameMode() {
        interactor.execute(new StartGameInputData(
                GameState.GameMode.ANTI_SET));

        interactor.execute(new StartGameInputData(
                GameState.GameMode.GHOST_SET));

        assertEquals(GameState.GameMode.GHOST_SET,
                gameState.getMode());

        assertEquals(GameState.GameMode.GHOST_SET,
                presenter.outputData.mode());
    }

    @Test
    void testPreserveExistingCards() {
        var originalField =
                new ArrayList<>(cardStuff.getField());

        var originalDeck =
                new ArrayList<>(cardStuff.getDeck());

        interactor.execute(new StartGameInputData(
                GameState.GameMode.ANTI_SET));

        assertSame(cardStuff, gameState.getCardStuff());
        assertEquals(originalField, cardStuff.getField());
        assertEquals(originalDeck, cardStuff.getDeck());
    }

    @Test
    void testPreserveExistingPlayer() {
        player.incrementScore();
        player.updateBestTime(100);

        interactor.execute(new StartGameInputData(
                GameState.GameMode.ANTI_SET));

        assertSame(player, gameState.getPlayer(1));
        assertEquals(1, gameState.getPlayers().size());
        assertEquals(1, player.getScore());
        assertEquals(100, player.getBestTime());
    }

    @Test
    void testPreserveTimeAndStatus() {
        gameState.setTime(50);
        gameState.setStatus(GameState.GameStatus.PAUSED);

        interactor.execute(new StartGameInputData(
                GameState.GameMode.ANTI_SET));

        assertEquals(50, gameState.getTime());
        assertEquals(GameState.GameStatus.PAUSED,
                gameState.getStatus());
    }

    @Test
    void testOutputData() {
        gameState.setTime(50);
        gameState.setStatus(GameState.GameStatus.PAUSED);

        interactor.execute(new StartGameInputData(
                GameState.GameMode.GHOST_SET));

        assertNotNull(presenter.outputData);

        assertEquals(GameState.GameMode.GHOST_SET,
                presenter.outputData.mode());

        assertEquals(GameState.PlayerMode.SINGLE_PLAYER,
                presenter.outputData.playerMode());

        assertEquals(GameState.GameStatus.PAUSED,
                presenter.outputData.status());

        assertEquals(50, presenter.outputData.time());

        assertEquals(cardStuff.getField(),
                new ArrayList<>(presenter.outputData.field().keySet()));

        for (var card : cardStuff.getCards(cardStuff.getField())) {
            assertArrayEquals(
                    card.getCharacteristics(),
                    presenter.outputData.field().get(card.getId()));
        }

        assertEquals(MessageType.START_GAME_RETURN,
                presenter.messageType);

        assertNull(presenter.errorMessage);
    }

    @Test
    void testPreserveSinglePlayerMode() {
        gameState.setPlayerMode(
                GameState.PlayerMode.SINGLE_PLAYER);

        interactor.execute(new StartGameInputData(
                GameState.GameMode.ANTI_SET));

        assertEquals(GameState.GameMode.ANTI_SET,
                gameState.getMode());

        assertEquals(GameState.PlayerMode.SINGLE_PLAYER,
                gameState.getPlayerMode());

        assertNotNull(presenter.outputData);

        assertEquals(GameState.PlayerMode.SINGLE_PLAYER,
                presenter.outputData.playerMode());
    }

    @Test
    void testPreserveMultiplayerMode() {
        gameState.setPlayerMode(
                GameState.PlayerMode.MULTIPLAYER);

        interactor.execute(new StartGameInputData(
                GameState.GameMode.GHOST_SET));

        assertEquals(GameState.GameMode.GHOST_SET,
                gameState.getMode());

        assertEquals(GameState.PlayerMode.MULTIPLAYER,
                gameState.getPlayerMode());

        assertNotNull(presenter.outputData);

        assertEquals(GameState.PlayerMode.MULTIPLAYER,
                presenter.outputData.playerMode());
    }

    @Test
    void testNullInput() {
        interactor.execute(null);
        assertFailure();
    }

    @Test
    void testMissingGameMode() {
        interactor.execute(new StartGameInputData(null));
        assertFailure();
    }

    private void assertSuccessfulMode(GameState.GameMode mode) {
        interactor.execute(new StartGameInputData(mode));

        assertEquals(mode, gameState.getMode());
        assertNotNull(presenter.outputData);
        assertEquals(mode, presenter.outputData.mode());

        assertEquals(MessageType.START_GAME_RETURN,
                presenter.messageType);

        assertNull(presenter.errorMessage);
    }

    private void assertFailure() {
        assertEquals("Please select a game mode.",
                presenter.errorMessage);

        assertNull(presenter.outputData);
        assertNull(presenter.messageType);

        assertEquals(GameState.GameMode.SET,
                gameState.getMode());

        assertEquals(GameState.PlayerMode.SINGLE_PLAYER,
                gameState.getPlayerMode());
    }

    private static class FakePresenter
            implements ServerOutputBoundary {

        private StartGameOutputData outputData;
        private MessageType messageType;
        private String errorMessage;

        @Override
        public void prepareSuccessView(
                MessageType type, NetworkMessage message) {

            this.messageType = type;
            this.outputData = (StartGameOutputData) message;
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
