package UnitTest;

import interface_adapters.board.BoardState;
import interface_adapters.board.BoardViewModel;
import interface_adapters.no_sets.NoSetsClientPresenter;
import interface_adapters.set_check.SetCheckClientPresenter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.no_sets.SetsOutputData;
import use_case.set_check.SetCheckOutputData;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class NoSetsPresenterTest {

    private BoardViewModel viewModel;
    private NoSetsClientPresenter presenter;

    @BeforeEach
    void setUp() {
        viewModel = new BoardViewModel();

        presenter = new NoSetsClientPresenter(
                viewModel);
    }

    private SetsOutputData createOutput() {
        ArrayList<Integer> field = new ArrayList<>();
        field.add(1);
        field.add(2);
        field.add(3);

        ArrayList<Integer> added = new ArrayList<>();
        added.add(1);
        added.add(2);
        added.add(3);
        return new SetsOutputData(field, added);
    }

    @Test
    void testSuccess() {
        SetsOutputData output = createOutput();
        presenter.prepareSuccessView(output);

        BoardState state = viewModel.getState();
        assertEquals(output.field(), state.getField());
        assertEquals(output.added(), state.getNewCards());
        assertEquals(BoardState.BoardEvent.FIELD_REFRESHED, state.getLastEvent());
    }

    @Test
    void testPrepareFailView() {
        presenter.prepareFailView("There are sets on the field.");

        assertEquals("There are sets on the field.",
                viewModel.getState().getErrorMessage());
    }

    @Test
    void testSuccessClearsPreviousError() {
        presenter.prepareFailView("There are sets on the field.");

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

        presenter.prepareFailView("There are sets on the field.");

        assertEquals(1, notificationCount[0]);
    }
}
