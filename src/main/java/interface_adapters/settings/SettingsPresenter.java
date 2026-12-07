package interface_adapters.settings;

import entity.GameState;
import interface_adapters.ViewManagerModel;
import interface_adapters.lobby.LobbyState;
import interface_adapters.lobby.LobbyViewModel;
import use_case.update_settings.SettingsData;
import use_case.update_settings.Theme;
import use_case.update_settings.UpdateSettingsOutputBoundary;
import use_case.update_settings.UpdateSettingsOutputData;

import java.util.ArrayList;
import java.util.Arrays;

public class SettingsPresenter implements UpdateSettingsOutputBoundary {

    private final SettingsViewModel settingsViewModel;
    private final LobbyViewModel lobbyViewModel;

    public SettingsPresenter(SettingsViewModel settingsViewModel, LobbyViewModel lobbyViewModel) {
        this.settingsViewModel = settingsViewModel;
        this.lobbyViewModel = lobbyViewModel;
    }

    @Override
    public void prepareSuccessView(UpdateSettingsOutputData outputData) {
        SettingsState state = settingsViewModel.getState();
        SettingsData settings = outputData.settings();

        state.setTheme(settings.theme().name());
        state.setThemeOptions(new ArrayList<>(Arrays.stream(Theme.values()).map(Enum::name).toList()));
        state.setReduceMotion(settings.reduceMotion());
        state.setColorblind(settings.colorblind());
        state.setDefaultMode(settings.defaultMode().name());
        state.setDefaultModeOptions(new ArrayList<>(Arrays.stream(GameState.GameMode.values()).map(Enum::name).toList()));
        state.setErrorMessage(null);

        settingsViewModel.notifyStateChanged();
        LobbyState lobbyState = lobbyViewModel.getState();
        lobbyState.setMode(settings.defaultMode());
        lobbyViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        settingsViewModel.getState().setErrorMessage(errorMessage);
        settingsViewModel.notifyStateChanged();
    }
}
