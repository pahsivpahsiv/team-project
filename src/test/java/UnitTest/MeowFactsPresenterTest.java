package UnitTest;

import interface_adapters.meow_facts.MeowFactsPresenter;
import interface_adapters.meow_facts.MeowFactsViewModel;
import interface_adapters.meow_facts.MeowFactsViewModelListener;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.meow_facts.MeowFactsOutputData;

import static org.junit.jupiter.api.Assertions.*;

class MeowFactsPresenterTest {

    private MeowFactsViewModel viewModel;
    private MeowFactsPresenter presenter;
    private int notifications;

    @BeforeEach
    void setUp() {
        viewModel = new MeowFactsViewModel();
        presenter = new MeowFactsPresenter(viewModel);
        notifications = 0;
    }

    @Test
    void testSuccessShowsFactAndClearsError() {
        viewModel.getState().setErrorMessage("Previous error");
        viewModel.addListener(() -> notifications++);

        presenter.prepareSuccessView(new MeowFactsOutputData("Cats sleep a lot."));

        assertEquals("Cats sleep a lot.", viewModel.getState().getFact());
        assertNull(viewModel.getState().getErrorMessage());
        assertEquals(1, notifications);
    }

    @Test
    void testFailureWithNoFactShowsFallback() {
        viewModel.addListener(() -> notifications++);

        presenter.prepareFailView("API ERROR");

        assertEquals(MeowFactsPresenter.FALLBACK_FACT, viewModel.getState().getFact());
        assertEquals("API ERROR", viewModel.getState().getErrorMessage());
        assertEquals(1, notifications);
    }

    @Test
    void testFailureKeepsThePreviousFact() {
        presenter.prepareSuccessView(new MeowFactsOutputData("Cats sleep a lot."));

        presenter.prepareFailView("API ERROR");

        assertEquals("Cats sleep a lot.", viewModel.getState().getFact());
        assertEquals("API ERROR", viewModel.getState().getErrorMessage());
    }

    @Test
    void testRemovedListenerIsNotNotified() {
        MeowFactsViewModelListener listener = () -> notifications++;
        viewModel.addListener(listener);
        viewModel.removeListener(listener);

        presenter.prepareSuccessView(new MeowFactsOutputData("Cats sleep a lot."));

        assertEquals(0, notifications);
    }
}
