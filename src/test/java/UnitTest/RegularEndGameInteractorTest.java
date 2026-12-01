package UnitTest;

import entity.CardStuff;
import entity.GameState;
import entity.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.regular_end_game.PlayerResult;
import use_case.regular_end_game.RegularEndGameInteractor;
import use_case.regular_end_game.RegularEndGameOutputBoundary;
import use_case.regular_end_game.RegularEndGameOutputData;

import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

public class RegularEndGameInteractorTest {

    private GameState gameState;
    private CardStuff cardStuff;
    private Player alice;
    private Player bob;
    private TestPresenter presenter;

    @BeforeEach
    void setUp() {
        alice = new Player("alice", 1);
        bob = new Player("bob", 2);
        cardStuff = new CardStuff();
        gameState = new GameState(cardStuff, GameState.GameMode.SET, new Player[] {alice, bob});
        gameState.setTime(300);
        presenter = new TestPresenter();

        // Alice found 3 sets, Bob found 1.
        alice.incrementScore();
        alice.incrementScore();
        alice.incrementScore();
        bob.incrementScore();
    }

    /** Empties the deck so the game is allowed to end. */
    private void emptyDeck() {
        cardStuff.getDeck().clear();
    }

    /** Replaces the field with exactly the given card ids. */
    private void setField(Integer... ids) {
        cardStuff.getField().clear();
        cardStuff.getField().addAll(Arrays.asList(ids));
    }

    @Test
    void testEndGame() {
        emptyDeck();
        RegularEndGameInteractor interactor =
                new RegularEndGameInteractor(presenter, gameState, ids -> false);

        interactor.execute();

        assertEquals(GameState.GameStatus.ENDED, gameState.getStatus());
        assertNull(presenter.errorMessage);
        assertNotNull(presenter.outputData);
        assertEquals(300, presenter.outputData.getTimePlayed());
        assertEquals(2, presenter.outputData.getResults().size());
        assertEquals(new ArrayList<>(Arrays.asList(1)), presenter.outputData.getWinnerIds());
    }

    @Test
    void testFinishedGameUpdatesBestTimes() {
        emptyDeck();
        new RegularEndGameInteractor(presenter, gameState, ids -> false).execute();

        assertEquals(300, alice.getBestTime());
        assertEquals(300, bob.getBestTime());
        for (PlayerResult result : presenter.outputData.getResults()) {
            assertEquals(300, result.getBestTime());
        }
    }

    @Test
    void testTieHasTwoWinners() {
        bob.incrementScore();
        bob.incrementScore();   // Bob now also has 3
        emptyDeck();

        new RegularEndGameInteractor(presenter, gameState, ids -> false).execute();

        ArrayList<Integer> winners = presenter.outputData.getWinnerIds();
        assertEquals(2, winners.size());
        assertTrue(winners.contains(1));
        assertTrue(winners.contains(2));
    }

    @Test
    void testDeckNotEmpty() {
        new RegularEndGameInteractor(presenter, gameState, ids -> false).execute();

        assertEquals(GameState.GameStatus.PLAYING, gameState.getStatus());
        assertNull(presenter.outputData);
        assertEquals("The deck still has cards.", presenter.errorMessage);
    }

    @Test
    void testSetStillOnField() {
        emptyDeck();
        new RegularEndGameInteractor(presenter, gameState, ids -> true).execute();

        assertEquals(GameState.GameStatus.PLAYING, gameState.getStatus());
        assertNull(presenter.outputData);
        assertEquals("There is still a set on the field.", presenter.errorMessage);
    }

    @Test
    void testAlreadyEnded() {
        emptyDeck();
        gameState.setStatus(GameState.GameStatus.ENDED);

        new RegularEndGameInteractor(presenter, gameState, ids -> false).execute();

        assertNull(presenter.outputData);
        assertEquals("The game has already ended.", presenter.errorMessage);
    }

    @Test
    void testRealCheckerFindsSet() {
        // Cards 1, 2, 3 differ only in their last feature (1, 2, 3), so they form a set.
        emptyDeck();
        setField(1, 2, 3, 10);

        new RegularEndGameInteractor(presenter, gameState).execute();

        assertEquals("There is still a set on the field.", presenter.errorMessage);
    }

    @Test
    void testRealCheckerNoSet() {
        // Cards 1, 2, 4 are {1,1,1,1}, {1,1,1,2}, {1,1,2,1}: not a set.
        emptyDeck();
        setField(1, 2, 4);

        new RegularEndGameInteractor(presenter, gameState).execute();

        assertNull(presenter.errorMessage);
        assertEquals(GameState.GameStatus.ENDED, gameState.getStatus());
    }

    @Test
    void testEmptyField() {
        emptyDeck();
        setField();

        new RegularEndGameInteractor(presenter, gameState).execute();

        assertEquals(GameState.GameStatus.ENDED, gameState.getStatus());
    }

    @Test
    void testGhostModeWithTooFewCards() {
        // Ghost set needs 6 cards, so 5 cards can never contain one.
        gameState.setMode(GameState.GameMode.GHOST_SET);
        emptyDeck();
        setField(1, 2, 3, 4, 5);

        new RegularEndGameInteractor(presenter, gameState).execute();

        assertEquals(GameState.GameStatus.ENDED, gameState.getStatus());
    }

    /**
     * Fake presenter used to capture the interactor's output.
     */
    private static class TestPresenter implements RegularEndGameOutputBoundary {

        private RegularEndGameOutputData outputData;
        private String errorMessage;

        @Override
        public void prepareSuccessView(RegularEndGameOutputData outputData) {
            this.outputData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }
}
