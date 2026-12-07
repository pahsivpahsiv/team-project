package UnitTest;

import entity.GameState;
import interface_adapters.ViewManagerModel;
import interface_adapters.board.BoardState;
import interface_adapters.board.BoardViewModel;
import interface_adapters.start_game.StartGamePresenter;
import use_case.start_game.StartGameOutputData;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;

import static org.junit.jupiter.api.Assertions.*;

class StartGamePresenterTest {

    private BoardViewModel viewModel;
    private ViewManagerModel viewManagerModel;
    private StartGamePresenter presenter;

    @BeforeEach
    void setUp() {
        viewModel = new BoardViewModel();
        viewManagerModel = new ViewManagerModel();

        presenter = new StartGamePresenter(
                viewModel, viewManagerModel);
    }

    private StartGameOutputData createOutputData() {
        LinkedHashMap<Integer, int[]> field =
                new LinkedHashMap<>();

        field.put(1, new int[]{1, 1, 1, 1});
        field.put(2, new int[]{1, 1, 1, 2});
        field.put(3, new int[]{1, 1, 1, 3});

        ArrayList<Integer> order = new ArrayList<>();
        order.add(1);
        order.add(2);
        order.add(3);

        return new StartGameOutputData(
                GameState.GameMode.ANTI_SET,
                GameState.PlayerMode.SINGLE_PLAYER,
                GameState.GameStatus.PLAYING,
                0,
                field,
                order
        );
    }

    @Test
    void testPrepareSuccessView() {
        presenter.prepareSuccessView(createOutputData());

        BoardState state = viewModel.getState();

        assertEquals(GameState.GameStatus.PLAYING,
                state.getStatus());

        assertEquals(0, state.getTime());
        assertNull(state.getErrorMessage());

        assertEquals(BoardState.BoardEvent.GAME_STARTED,
                state.getLastEvent());
        assertEquals(4, state.getSetSize());
    }

    @Test
    void testFieldUpdated() {
        StartGameOutputData outputData = createOutputData();

        presenter.prepareSuccessView(outputData);

        var actualField = viewModel.getState().getCardMap();

        assertEquals(outputData.cardMap().keySet(),
                actualField.keySet());

        outputData.cardMap().forEach((id, characteristics) ->
                assertArrayEquals(characteristics,
                        actualField.get(id)));
    }

    @Test
    void testSwitchToGameView() {
        presenter.prepareSuccessView(createOutputData());

        assertEquals(BoardViewModel.VIEW_NAME,
                viewManagerModel.getCurrentViewName());
    }

    @Test
    void testPrepareFailView() {
        presenter.prepareFailView("Please select a game mode.");

        assertEquals("Please select a game mode.",
                viewModel.getState().getErrorMessage());
    }

    @Test
    void testSuccessClearsPreviousError() {
        presenter.prepareFailView("Please select a game mode.");

        presenter.prepareSuccessView(createOutputData());

        assertNull(viewModel.getState().getErrorMessage());
    }

    @Test
    void testFailureDoesNotSwitchView() {
        viewManagerModel.setState("lobby");

        presenter.prepareFailView("Please select a game mode.");

        assertEquals("lobby",
                viewManagerModel.getCurrentViewName());
    }

    @Test
    void testSuccessNotifiesListener() {
        int[] notificationCount = {0};

        viewModel.addListener(() -> notificationCount[0]++);

        presenter.prepareSuccessView(createOutputData());

        assertEquals(1, notificationCount[0]);
    }

    @Test
    void testFailureNotifiesListener() {
        int[] notificationCount = {0};

        viewModel.addListener(() -> notificationCount[0]++);

        presenter.prepareFailView("Please select a game mode.");

        assertEquals(1, notificationCount[0]);
    }

    @Test
    void testSuccessNotifiesViewManager() {
        int[] notificationCount = {0};

        viewManagerModel.addListener(
                () -> notificationCount[0]++);

        presenter.prepareSuccessView(createOutputData());

        assertEquals(1, notificationCount[0]);
    }

    @Test
    void testFailureDoesNotNotifyViewManager() {
        int[] notificationCount = {0};

        viewManagerModel.addListener(
                () -> notificationCount[0]++);

        presenter.prepareFailView("Please select a game mode.");

        assertEquals(0, notificationCount[0]);
    }
}