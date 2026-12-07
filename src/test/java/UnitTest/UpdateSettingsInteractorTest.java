package UnitTest;

import entity.GameState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.update_settings.SettingsData;
import use_case.update_settings.SettingsDataAccessInterface;
import use_case.update_settings.Theme;
import use_case.update_settings.UpdateSettingsInputData;
import use_case.update_settings.UpdateSettingsInteractor;
import use_case.update_settings.UpdateSettingsOutputBoundary;
import use_case.update_settings.UpdateSettingsOutputData;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class UpdateSettingsInteractorTest {

    private static final SettingsData INITIAL =
            new SettingsData(Theme.LIGHT, false, false, GameState.GameMode.SET);

    private InMemorySettingsDataAccess dataAccess;
    private TestPresenter presenter;
    private UpdateSettingsInteractor interactor;

    @BeforeEach
    void setUp() {
        dataAccess = new InMemorySettingsDataAccess(INITIAL);
        presenter = new TestPresenter();
        interactor = new UpdateSettingsInteractor(dataAccess, presenter);
    }

    @Test
    void testUpdateThemeOnly() {
        interactor.execute(new UpdateSettingsInputData(Theme.DARK, null, null, null));

        SettingsData expected = new SettingsData(Theme.DARK, false, false, GameState.GameMode.SET);
        assertEquals(expected, dataAccess.saved);
        assertEquals(expected, presenter.outputData.settings());
        assertNull(presenter.errorMessage);
    }

    @Test
    void testUpdateReduceMotionOnly() {
        interactor.execute(new UpdateSettingsInputData(null, true, null, null));

        assertEquals(new SettingsData(Theme.LIGHT, true, false, GameState.GameMode.SET),
                presenter.outputData.settings());
    }

    @Test
    void testUpdateColorblindOnly() {
        interactor.execute(new UpdateSettingsInputData(null, null, true, null));

        assertEquals(new SettingsData(Theme.LIGHT, false, true, GameState.GameMode.SET),
                presenter.outputData.settings());
    }

    @Test
    void testUpdateDefaultModeOnly() {
        interactor.execute(new UpdateSettingsInputData(null, null, null, GameState.GameMode.GHOST_SET));

        assertEquals(new SettingsData(Theme.LIGHT, false, false, GameState.GameMode.GHOST_SET),
                presenter.outputData.settings());
    }

    @Test
    void testUpdateAllFields() {
        interactor.execute(new UpdateSettingsInputData(
                Theme.DARK, true, true, GameState.GameMode.ANTI_SET));

        SettingsData expected = new SettingsData(Theme.DARK, true, true, GameState.GameMode.ANTI_SET);
        assertEquals(expected, dataAccess.saved);
        assertEquals(expected, presenter.outputData.settings());
    }

    @Test
    void testEmptyUpdateKeepsCurrentSettings() {
        interactor.execute(new UpdateSettingsInputData(null, null, null, null));

        assertEquals(INITIAL, dataAccess.saved);
        assertEquals(INITIAL, presenter.outputData.settings());
    }

    @Test
    void testUpdatesBuildOnPreviousSave() {
        interactor.execute(new UpdateSettingsInputData(Theme.DARK, null, null, null));
        interactor.execute(new UpdateSettingsInputData(null, true, null, null));

        assertEquals(new SettingsData(Theme.DARK, true, false, GameState.GameMode.SET),
                presenter.outputData.settings());
    }

    @Test
    void testSaveFailure() {
        dataAccess.failOnSave = true;

        interactor.execute(new UpdateSettingsInputData(Theme.DARK, null, null, null));

        assertEquals("Settings were not set, you fool, you buffoon, something went wrong!", presenter.errorMessage);
        assertNull(presenter.outputData);
        assertEquals(INITIAL, dataAccess.load());
    }

    private static class InMemorySettingsDataAccess implements SettingsDataAccessInterface {

        private SettingsData current;
        private SettingsData saved;
        private boolean failOnSave;

        InMemorySettingsDataAccess(SettingsData initial) {
            this.current = initial;
        }

        @Override
        public SettingsData load() {
            return current;
        }

        @Override
        public void save(SettingsData settings) throws IOException {
            if (failOnSave) {
                throw new IOException("disk full! treat your computer more nicely");
            }
            current = settings;
            saved = settings;
        }
    }

    private static class TestPresenter implements UpdateSettingsOutputBoundary {

        private UpdateSettingsOutputData outputData;
        private String errorMessage;

        @Override
        public void prepareSuccessView(UpdateSettingsOutputData outputData) {
            this.outputData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }
}
