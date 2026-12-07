package UnitTest;

import entity.CardStuff;
import entity.GameState;
import entity.Player;
import network.messages.NetworkMessage;
import network.messages.MessageType;
import network.server.outputs.ServerOutputBoundary;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;
import use_case.end_game.EndGameInputData;
import use_case.end_game.EndGameInteractor;
import use_case.end_game.EndGameOutputData;
import use_case.regular_end_game.PlayerResult;

import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class EndGameInteractorTest {

    /** A presenter that records what the interactor sent it, so tests can assert on it. */
    private static class RecordingPresenter implements ServerOutputBoundary {
        MessageType successType;
        EndGameOutputData successData;
        String failMessage;

        @Override
        public void prepareSuccessView(MessageType type, NetworkMessage outputData) {
            successType = type;
            successData = (EndGameOutputData) outputData;
        }

        @Override
        public void prepareFailView(String message) {
            failMessage = message;
        }
    }

    private GameState gameState;
    private Player player;
    private RecordingPresenter presenter;
    private EndGameInteractor interactor;

    @BeforeEach
    void setUp() {
        player = new Player("alice", 1);
        gameState = new GameState(new CardStuff(), GameState.GameMode.SET, new Player[] {player});
        gameState.setTime(120);
        player.incrementScore();
        player.incrementScore();
        presenter = new RecordingPresenter();
        interactor = new EndGameInteractor(presenter, gameState);
    }

    @Test
    void endingAGameInProgressShowsResults() {
        interactor.execute(new EndGameInputData(1));

        assertEquals(GameState.GameStatus.ENDED, gameState.getStatus());
        assertNull(presenter.failMessage);
        assertEquals(MessageType.EARLY_END_GAME_RETURN, presenter.successType);
        assertNotNull(presenter.successData);
        assertEquals(1, presenter.successData.id());
        assertEquals(2, presenter.successData.score());
        assertEquals(120, presenter.successData.timePlayed());
        assertEquals(new ArrayList<>(List.of(new PlayerResult(1, "alice", 2, -1))), presenter.successData.results());
    }

    @Test
    void aPausedGameCanBeEnded() {
        gameState.setStatus(GameState.GameStatus.PAUSED);

        interactor.execute(new EndGameInputData(1));

        assertEquals(GameState.GameStatus.ENDED, gameState.getStatus());
        assertNotNull(presenter.successData);
    }

    @Test
    void endingAnAlreadyEndedGameFails() {
        gameState.setStatus(GameState.GameStatus.ENDED);

        interactor.execute(new EndGameInputData(1));

        assertNull(presenter.successData);
        assertNotNull(presenter.failMessage);
    }

    @Test
    void endingEarlyDoesNotSetABestTime() {
        // I've assumed that a game ended early is not recorded as a best time.
        interactor.execute(new EndGameInputData(1));

        assertEquals(-1, player.getBestTime());
    }

    @Test
    void endingWithAnUnknownPlayerFails() {
        interactor.execute(new EndGameInputData(99));

        assertEquals(GameState.GameStatus.PLAYING, gameState.getStatus());
        assertNull(presenter.successData);
        assertEquals("Unknown player.", presenter.failMessage);
    }

    @Test
    void inputDataReceivedSuccessfully() {
        ObjectMapper mapper = new ObjectMapper();
        EndGameInputData sent = new EndGameInputData(1);

        EndGameInputData received =
                mapper.treeToValue(mapper.valueToTree(sent), EndGameInputData.class);

        assertEquals(sent, received);
    }
}
