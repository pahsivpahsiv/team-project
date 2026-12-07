package UnitTest;

import entity.GameState;
import interface_adapters.ViewManagerModel;
import interface_adapters.lobby.LobbyViewModel;
import interface_adapters.settings.SettingsPresenter;
import interface_adapters.settings.SettingsState;
import interface_adapters.settings.SettingsViewModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.update_settings.SettingsData;
import use_case.update_settings.Theme;
import use_case.update_settings.UpdateSettingsOutputData;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SettingsPresenterTest {

    private SettingsViewModel viewModel;
    private SettingsPresenter presenter;
    private LobbyViewModel viewManagerModel;
    private int notifications;

    @BeforeEach
    void setUp() {
        viewModel = new SettingsViewModel();
        viewManagerModel = new LobbyViewModel();
        presenter = new SettingsPresenter(viewModel, viewManagerModel);
        notifications = 0;
        viewModel.addListener(() -> notifications++);
    }

    @Test
    void testSuccessCopiesSettingsIntoState() {
        presenter.prepareSuccessView(new UpdateSettingsOutputData(
                new SettingsData(Theme.DARK, true, true, GameState.GameMode.ANTI_SET)));

        SettingsState state = viewModel.getState();
        assertEquals("DARK", state.getTheme());
        assertTrue(state.isReduceMotion());
        assertTrue(state.isColorblind());
        assertEquals("ANTI_SET", state.getDefaultMode());
        assertNull(state.getErrorMessage());
        assertEquals(1, notifications);
    }

    @Test
    void testSuccessClearsPreviousError() {
        presenter.prepareFailView("fail.");
        presenter.prepareSuccessView(new UpdateSettingsOutputData(
                new SettingsData(Theme.LIGHT, false, false, GameState.GameMode.SET)));

        assertNull(viewModel.getState().getErrorMessage());
        assertEquals(2, notifications);
    }

    @Test
    void testFailSetsErrorAndKeepsSettings() {
        presenter.prepareSuccessView(new UpdateSettingsOutputData(
                new SettingsData(Theme.DARK, true, false, GameState.GameMode.SET)));
        presenter.prepareFailView("fail.");

        SettingsState state = viewModel.getState();
        assertEquals("fail.", state.getErrorMessage());
        assertEquals("DARK", state.getTheme());
        assertTrue(state.isReduceMotion());
    }

    @Test
    void testSuccessFillsOptionLists() {
        presenter.prepareSuccessView(new UpdateSettingsOutputData(
                new SettingsData(Theme.SYSTEM, false, false, GameState.GameMode.SET)));

        SettingsState state = viewModel.getState();
        assertEquals(List.of("SYSTEM", "DARK", "LIGHT"), state.getThemeOptions());
        assertEquals(List.of("SET", "ANTI_SET", "GHOST_SET"), state.getDefaultModeOptions());
    }

    @Test
    void testRemovedListenerIsNotNotified() {
        int[] count = {0};
        interface_adapters.settings.SettingsViewModelListener listener = () -> count[0]++;
        viewModel.addListener(listener);
        viewModel.removeListener(listener);

        presenter.prepareFailView("x");

        assertEquals(0, count[0]);
    }
}
