package UnitTest;

import entity.CardStuff;
import entity.GameState;
import entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.pause_game.PauseGameAction;
import use_case.pause_game.PauseGameInputData;
import use_case.pause_game.PauseGameInteractor;
import use_case.pause_game.PauseGameOutputBoundary;
import use_case.pause_game.PauseGameOutputData;

import static org.junit.jupiter.api.Assertions.*;

class PauseGameInteractorTest {

    private GameState gameState;
    private TestPresenter presenter;
    private PauseGameInteractor interactor;

    @BeforeEach
    void setUp() {
        gameState = new GameState(
                new CardStuff(),
                GameState.GameMode.SET,
                new Player[]{new Player("TestPlayer", 1)}
        );

        presenter = new TestPresenter();
        interactor = new PauseGameInteractor(presenter, gameState);
    }

    @Test
    void testPauseGame() {
        interactor.execute(
                new PauseGameInputData(PauseGameAction.PAUSE)
        );

        assertEquals(GameState.GameStatus.PAUSED,
                gameState.getStatus());
        assertNotNull(presenter.outputData);
        assertEquals(GameState.GameStatus.PAUSED,
                presenter.outputData.getStatus());
        assertNull(presenter.errorMessage);
    }

    @Test
    void testResumeGame() {
        gameState.setStatus(GameState.GameStatus.PAUSED);

        interactor.execute(
                new PauseGameInputData(PauseGameAction.RESUME)
        );

        assertEquals(GameState.GameStatus.PLAYING,
                gameState.getStatus());
        assertNotNull(presenter.outputData);
        assertEquals(GameState.GameStatus.PLAYING,
                presenter.outputData.getStatus());
        assertNull(presenter.errorMessage);
    }

    @Test
    void testPauseAlreadyPausedGame() {
        gameState.setStatus(GameState.GameStatus.PAUSED);

        interactor.execute(
                new PauseGameInputData(PauseGameAction.PAUSE)
        );

        assertEquals(GameState.GameStatus.PAUSED,
                gameState.getStatus());
        assertNull(presenter.outputData);
        assertEquals("The game is already paused.",
                presenter.errorMessage);
    }

    @Test
    void testResumeAlreadyPlayingGame() {
        interactor.execute(
                new PauseGameInputData(PauseGameAction.RESUME)
        );

        assertEquals(GameState.GameStatus.PLAYING,
                gameState.getStatus());
        assertNull(presenter.outputData);
        assertEquals("The game is already playing.",
                presenter.errorMessage);
    }

    @Test
    void testPauseEndedGame() {
        gameState.setStatus(GameState.GameStatus.ENDED);

        interactor.execute(
                new PauseGameInputData(PauseGameAction.PAUSE)
        );

        assertEquals(GameState.GameStatus.ENDED,
                gameState.getStatus());
        assertNull(presenter.outputData);
        assertEquals("Cannot pause a game that has ended.",
                presenter.errorMessage);
    }

    @Test
    void testResumeEndedGame() {
        gameState.setStatus(GameState.GameStatus.ENDED);

        interactor.execute(
                new PauseGameInputData(PauseGameAction.RESUME)
        );

        assertEquals(GameState.GameStatus.ENDED,
                gameState.getStatus());
        assertNull(presenter.outputData);
        assertEquals("Cannot resume a game that has ended.",
                presenter.errorMessage);
    }

    @Test
    void testNullInputData() {
        interactor.execute(null);

        assertEquals(GameState.GameStatus.PLAYING,
                gameState.getStatus());
        assertNull(presenter.outputData);
        assertEquals("Invalid game action.",
                presenter.errorMessage);
    }

    @Test
    void testNullAction() {
        interactor.execute(new PauseGameInputData(null));

        assertEquals(GameState.GameStatus.PLAYING,
                gameState.getStatus());
        assertNull(presenter.outputData);
        assertEquals("Invalid game action.",
                presenter.errorMessage);
    }

    /**
     * Fake presenter used to capture the interactor's output.
     */
    private static class TestPresenter
            implements PauseGameOutputBoundary {

        private PauseGameOutputData outputData;
        private String errorMessage;

        @Override
        public void prepareSuccessView(PauseGameOutputData outputData) {
            this.outputData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }
}