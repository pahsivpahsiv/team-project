package UnitTest;

import entity.Card;
import entity.CardStuff;
import entity.GameState;
import entity.Player;
import network.messages.NetworkMessage;
import network.messages.message_types.MessageType;
import network.server.outputs.ServerOutputBoundary;
import org.junit.jupiter.api.Test;
import use_case.no_sets.*;

import java.net.Socket;
import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

public class NoSetsInteractorTest {
    private static class RecordingPresenter implements ServerOutputBoundary {
        SetsOutputData successData;
        String failMessage;

        @Override
        public void prepareSuccessView(MessageType type, NetworkMessage outputData) {
            successData = (SetsOutputData)outputData;
        }

        @Override
        public void prepareFailView(String message) {
            failMessage = message;
        }

        // TODO: This is a temporary fix. This interface shouldn't force addPlayer.
        @Override
        public int addPlayer(int id, Socket socket) {return 0;}
    }

    @Test
    void testExecuteSuccess() {
        CardStuff cardStuff = new CardStuff();
        Player player = new Player("alice", 1);
        GameState gameState = new GameState(cardStuff, GameState.GameMode.SET, new Player[] {player});
        RecordingPresenter presenter = new RecordingPresenter();
        NormalSetChecker setChecker = new NormalSetChecker(cardStuff);
        NoSetsInteractor interactor = new NoSetsInteractor(presenter, gameState, setChecker);
        ArrayList<Integer> fakeField = new ArrayList<>();

        fakeField.add(1);
        fakeField.add(41);
        fakeField.add(1);
        fakeField.add(41);

        fakeField.add(11);
        fakeField.add(11);
        fakeField.add(37);
        fakeField.add(37);

        fakeField.add(61);
        fakeField.add(61);
        fakeField.add(79);
        fakeField.add(79);

        interactor.execute(new NoSetsInputData(fakeField));
        assertNull(presenter.failMessage);
        assertNotNull(presenter.successData);
        assertEquals(15, presenter.successData.field().size());
    }

    @Test
    void testExecuteFail() {
        CardStuff cardStuff = new CardStuff();
        Player player = new Player("alice", 1);
        GameState gameState = new GameState(cardStuff, GameState.GameMode.SET, new Player[] {player});
        RecordingPresenter presenter = new RecordingPresenter();
        NormalSetChecker setChecker = new NormalSetChecker(cardStuff);
        NoSetsInteractor interactor = new NoSetsInteractor(presenter, gameState, setChecker);

        interactor.execute(new NoSetsInputData(cardStuff.getDeck()));
        assertNull(presenter.successData);
        assertNotNull(presenter.failMessage);
    }

}
