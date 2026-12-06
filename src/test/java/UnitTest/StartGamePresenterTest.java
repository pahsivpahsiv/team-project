package UnitTest;

import entity.GameState;
import interface_adapters.start_game.StartGamePresenter;
import interface_adapters.start_game.StartGameState;
import interface_adapters.start_game.StartGameViewModel;
import use_case.start_game.StartGameOutputData;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StartGamePresenterTest {

    private StartGameViewModel viewModel;
    private StartGamePresenter presenter;

    @BeforeEach
    void setUp() {
        viewModel = new StartGameViewModel();
        presenter = new StartGamePresenter(viewModel);
    }

    @Test
    void testPrepareSuccessView() {
        StartGameOutputData outputData = new StartGameOutputData(
                GameState.GameMode.SET,
                GameState.PlayerMode.SINGLE_PLAYER,
                GameState.GameStatus.PLAYING,
                0,
                List.of(1, 2, 3)
        );

        presenter.prepareSuccessView(outputData);

        StartGameState state = viewModel.getState();

        assertEquals(GameState.GameMode.SET, state.getMode());
        assertEquals(GameState.PlayerMode.SINGLE_PLAYER,
                state.getPlayerMode());
        assertEquals(GameState.GameStatus.PLAYING, state.getStatus());
        assertEquals(0, state.getTime());
        assertEquals(List.of(1, 2, 3), state.getField());
        assertTrue(state.isGameStarted());
        assertNull(state.getErrorMessage());
    }

    @Test
    void testPrepareSuccessViewAntiSet() {
        StartGameOutputData outputData = new StartGameOutputData(
                GameState.GameMode.ANTI_SET,
                GameState.PlayerMode.SINGLE_PLAYER,
                GameState.GameStatus.PLAYING,
                0,
                List.of(4, 5, 6)
        );

        presenter.prepareSuccessView(outputData);

        assertEquals(GameState.GameMode.ANTI_SET,
                viewModel.getState().getMode());
        assertTrue(viewModel.getState().isGameStarted());
    }

    @Test
    void testPrepareSuccessViewGhostSet() {
        StartGameOutputData outputData = new StartGameOutputData(
                GameState.GameMode.GHOST_SET,
                GameState.PlayerMode.SINGLE_PLAYER,
                GameState.GameStatus.PLAYING,
                0,
                List.of(7, 8, 9)
        );

        presenter.prepareSuccessView(outputData);

        assertEquals(GameState.GameMode.GHOST_SET,
                viewModel.getState().getMode());
        assertTrue(viewModel.getState().isGameStarted());
    }

    @Test
    void testPrepareFailView() {
        presenter.prepareFailView("Please select a game mode.");

        StartGameState state = viewModel.getState();

        assertFalse(state.isGameStarted());
        assertEquals("Please select a game mode.",
                state.getErrorMessage());
    }

    @Test
    void testSuccessClearsPreviousError() {
        presenter.prepareFailView("Please select a game mode.");

        StartGameOutputData outputData = new StartGameOutputData(
                GameState.GameMode.SET,
                GameState.PlayerMode.SINGLE_PLAYER,
                GameState.GameStatus.PLAYING,
                0,
                List.of(1, 2, 3)
        );

        presenter.prepareSuccessView(outputData);

        assertNull(viewModel.getState().getErrorMessage());
        assertTrue(viewModel.getState().isGameStarted());
    }

    @Test
    void testFailureAfterSuccess() {
        StartGameOutputData outputData = new StartGameOutputData(
                GameState.GameMode.SET,
                GameState.PlayerMode.SINGLE_PLAYER,
                GameState.GameStatus.PLAYING,
                0,
                List.of(1, 2, 3)
        );

        presenter.prepareSuccessView(outputData);
        presenter.prepareFailView("Please select a game mode.");

        assertFalse(viewModel.getState().isGameStarted());
        assertEquals("Please select a game mode.",
                viewModel.getState().getErrorMessage());
    }

    @Test
    void testSuccessNotifiesListener() {
        int[] notificationCount = {0};

        viewModel.addListener(() -> notificationCount[0]++);

        StartGameOutputData outputData = new StartGameOutputData(
                GameState.GameMode.SET,
                GameState.PlayerMode.SINGLE_PLAYER,
                GameState.GameStatus.PLAYING,
                0,
                List.of(1, 2, 3)
        );

        presenter.prepareSuccessView(outputData);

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
    void testSinglePlayerMode() {
        StartGameOutputData outputData = new StartGameOutputData(
                GameState.GameMode.SET,
                GameState.PlayerMode.SINGLE_PLAYER,
                GameState.GameStatus.PLAYING,
                0,
                List.of(1, 2, 3)
        );

        presenter.prepareSuccessView(outputData);

        assertEquals(GameState.PlayerMode.SINGLE_PLAYER,
                viewModel.getState().getPlayerMode());
    }

    @Test
    void testMultiplayerMode() {
        StartGameOutputData outputData = new StartGameOutputData(
                GameState.GameMode.SET,
                GameState.PlayerMode.MULTIPLAYER,
                GameState.GameStatus.PLAYING,
                0,
                List.of(1, 2, 3)
        );

        presenter.prepareSuccessView(outputData);

        assertEquals(GameState.PlayerMode.MULTIPLAYER,
                viewModel.getState().getPlayerMode());
    }
}
