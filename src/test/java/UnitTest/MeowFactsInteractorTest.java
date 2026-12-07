package UnitTest;

import use_case.meow_facts.MeowFactsDataAccessInterface;
import entity.CardStuff;
import interface_adapters.meow_facts.MeowFactsPresenter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.meow_facts.MeowFactsInteractor;
import use_case.meow_facts.MeowFactsOutputBoundary;
import use_case.set_check.GhostSetChecker;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class MeowFactsInteractorTest {
    private MeowFactsTestPresenter presenter;
    private MeowFactsFakeApiAccess fakeApi;
    private MeowFactsInteractor interactor;
    @BeforeEach
    void initialize() {
        presenter = new MeowFactsTestPresenter();
        fakeApi = new MeowFactsFakeApiAccess();
        interactor = new MeowFactsInteractor(presenter, fakeApi);
    }
    @Test
    void testMeowFactsInteractorSuccess() {
        fakeApi.prepareSuccess();
        interactor.execute();
        assertAll(
                () -> assertTrue(presenter.successful, "Successful flag."),
                () -> assertFalse(presenter.failed, "No Failed flag."),
            () -> assertNotNull(presenter.outputData, "Output Data exists."),
            () -> assertFalse(presenter.outputData.body().isEmpty(), "Body is initialized.")
        );
    }
    @Test
    void testMeowFactsInteractorFailure() {
        fakeApi.prepareFailure();
        interactor.execute();
        assertTrue(presenter.failed, "Failed flag.");
        assertFalse(presenter.successful, "No Successful flag.");
    }
}