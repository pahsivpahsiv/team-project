package UnitTest;

import interface_adapters.board.BoardState;
import interface_adapters.board.BoardViewModel;
import interface_adapters.set_check.SetCheckClientPresenter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.set_check.SetCheckOutputData;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class SetCheckPresenterTest {

    private BoardViewModel viewModel;
    private SetCheckClientPresenter presenter;

    @BeforeEach
    void setUp() {
        viewModel = new BoardViewModel();
        viewModel.getState().setPlayerId(1);

        presenter = new SetCheckClientPresenter(
                viewModel);
    }

    private SetCheckOutputData createOutput() {
        ArrayList<Integer> field = new ArrayList<>();
        field.add(1);
        field.add(2);
        field.add(3);

        ArrayList<Integer> added = new ArrayList<>();
        added.add(1);
        added.add(2);
        added.add(3);
        return new SetCheckOutputData(field, added, 1, 1);
    }

    @Test
    void testSuccess() {
        SetCheckOutputData output = createOutput();
        presenter.prepareSuccessView(output);

        BoardState state = viewModel.getState();
        assertEquals(output.field(), state.getField());
        assertEquals(output.added(), state.getNewCards());
        assertEquals(1, state.getScore(1));
        assertEquals(1, state.getPlayerId());
        assertEquals(BoardState.BoardEvent.SET_ACCEPTED, state.getLastEvent());
    }

    @Test
    void testPrepareFailView() {
        presenter.prepareFailView("This is not a set.");

        assertEquals("This is not a set.",
                viewModel.getState().getErrorMessage());
        assertEquals(BoardState.BoardEvent.SET_REJECTED, viewModel.getState().getLastEvent());
    }

    @Test
    void testSuccessClearsPreviousError() {
        presenter.prepareFailView("This is not a set.");

        presenter.prepareSuccessView(createOutput());

        assertNull(viewModel.getState().getErrorMessage());
    }

    @Test
    void testSuccessNotifiesListener() {
        int[] notificationCount = {0};

        viewModel.addListener(() -> notificationCount[0]++);

        presenter.prepareSuccessView(createOutput());

        assertEquals(1, notificationCount[0]);
    }

    @Test
    void testFailureNotifiesListener() {
        int[] notificationCount = {0};

        viewModel.addListener(() -> notificationCount[0]++);

        presenter.prepareFailView("This is not a set.");

        assertEquals(1, notificationCount[0]);
    }
}
