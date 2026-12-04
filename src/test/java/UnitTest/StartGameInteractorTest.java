package UnitTest;

import entity.GameState;
import entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.start_game.*;

import static org.junit.jupiter.api.Assertions.*;

class StartGameInteractorTest {

    private StartGameInteractor interactor;
    private FakePresenter presenter;
    private FakeGameStateAccess gameStateAccess;
    private Player player;

    @BeforeEach
    void setUp() {
        presenter = new FakePresenter();
        gameStateAccess = new FakeGameStateAccess();

        interactor = new StartGameInteractor(
                presenter, gameStateAccess);

        player = new Player("Player1", 1);
    }

    @Test
    void testStartNormalSet() {
        interactor.execute(new StartGameInputData(
                GameState.GameMode.SET,
                new Player[]{player}));

        assertNotNull(gameStateAccess.gameState);
        assertEquals(GameState.GameMode.SET,
                gameStateAccess.gameState.getMode());
        assertNotNull(presenter.outputData);
        assertNull(presenter.errorMessage);
    }

    @Test
    void testStartAntiSet() {
        interactor.execute(new StartGameInputData(
                GameState.GameMode.ANTI_SET,
                new Player[]{player}));

        assertEquals(GameState.GameMode.ANTI_SET,
                gameStateAccess.gameState.getMode());
    }

    @Test
    void testStartGhostSet() {
        interactor.execute(new StartGameInputData(
                GameState.GameMode.GHOST_SET,
                new Player[]{player}));

        assertEquals(GameState.GameMode.GHOST_SET,
                gameStateAccess.gameState.getMode());
    }

    @Test
    void testInitialGameState() {
        interactor.execute(new StartGameInputData(
                GameState.GameMode.SET,
                new Player[]{player}));

        GameState gameState = gameStateAccess.gameState;

        assertEquals(GameState.GameStatus.PLAYING,
                gameState.getStatus());
        assertEquals(0, gameState.getTime());
        assertSame(player, gameState.getPlayer(1));
    }

    @Test
    void testInitialCards() {
        interactor.execute(new StartGameInputData(
                GameState.GameMode.SET,
                new Player[]{player}));

        assertEquals(12, gameStateAccess.gameState
                .getCardStuff().getField().size());

        assertEquals(69, gameStateAccess.gameState
                .getCardStuff().getDeck().size());
    }

    @Test
    void testFreshGameState() {
        interactor.execute(new StartGameInputData(
                GameState.GameMode.SET,
                new Player[]{player}));

        GameState firstGame = gameStateAccess.gameState;

        interactor.execute(new StartGameInputData(
                GameState.GameMode.ANTI_SET,
                new Player[]{player}));

        GameState secondGame = gameStateAccess.gameState;

        assertNotSame(firstGame, secondGame);
        assertNotSame(firstGame.getCardStuff(),
                secondGame.getCardStuff());
    }

    @Test
    void testResetScore() {
        player.incrementScore();
        player.incrementScore();

        interactor.execute(new StartGameInputData(
                GameState.GameMode.SET,
                new Player[]{player}));

        assertEquals(0, player.getScore());
    }

    @Test
    void testPreserveBestTime() {
        player.updateBestTime(100);

        interactor.execute(new StartGameInputData(
                GameState.GameMode.SET,
                new Player[]{player}));

        assertEquals(100, player.getBestTime());
    }

    @Test
    void testMultiplePlayers() {
        Player secondPlayer = new Player("Player2", 2);

        interactor.execute(new StartGameInputData(
                GameState.GameMode.SET,
                new Player[]{player, secondPlayer}));

        assertSame(player,
                gameStateAccess.gameState.getPlayer(1));

        assertSame(secondPlayer,
                gameStateAccess.gameState.getPlayer(2));
    }

    @Test
    void testNullInput() {
        interactor.execute(null);

        assertFailure("Please select a game mode.");
    }

    @Test
    void testMissingGameMode() {
        interactor.execute(new StartGameInputData(
                null, new Player[]{player}));

        assertFailure("Please select a game mode.");
    }

    @Test
    void testNullPlayers() {
        interactor.execute(new StartGameInputData(
                GameState.GameMode.SET, null));

        assertFailure("At least one player is required.");
    }

    @Test
    void testEmptyPlayers() {
        interactor.execute(new StartGameInputData(
                GameState.GameMode.SET, new Player[]{}));

        assertFailure("At least one player is required.");
    }

    @Test
    void testNullPlayer() {
        interactor.execute(new StartGameInputData(
                GameState.GameMode.SET,
                new Player[]{null}));

        assertFailure("Invalid player.");
    }

    @Test
    void testDuplicatePlayerIds() {
        Player secondPlayer = new Player("Player2", 1);

        interactor.execute(new StartGameInputData(
                GameState.GameMode.SET,
                new Player[]{player, secondPlayer}));

        assertFailure("Players cannot have duplicate IDs.");
    }

    private void assertFailure(String expectedMessage) {
        assertEquals(expectedMessage, presenter.errorMessage);
        assertNull(presenter.outputData);
        assertNull(gameStateAccess.gameState);
    }

    private static class FakePresenter
            implements StartGameOutputBoundary {

        private StartGameOutputData outputData;
        private String errorMessage;

        @Override
        public void prepareSuccessView(
                StartGameOutputData outputData) {
            this.outputData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }

    private static class FakeGameStateAccess
            implements StartGameGameStateAccessInterface {

        private GameState gameState;

        @Override
        public void setGameState(GameState gameState) {
            this.gameState = gameState;
        }
    }
}