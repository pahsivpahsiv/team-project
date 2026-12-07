package interface_adapters.settings;

import use_case.update_settings.SettingsData;
import use_case.update_settings.UpdateSettingsOutputBoundary;
import use_case.update_settings.UpdateSettingsOutputData;

public class SettingsPresenter implements UpdateSettingsOutputBoundary {

    private final SettingsViewModel settingsViewModel;

    public SettingsPresenter(SettingsViewModel settingsViewModel) {
        this.settingsViewModel = settingsViewModel;
    }

    @Override
    public void prepareSuccessView(UpdateSettingsOutputData outputData) {
        SettingsState state = settingsViewModel.getState();
        SettingsData settings = outputData.settings();

        state.setTheme(settings.theme());
        state.setReduceMotion(settings.reduceMotion());
        state.setColorblind(settings.colorblind());
        state.setDefaultMode(settings.defaultMode());
        state.setErrorMessage(null);

        settingsViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        settingsViewModel.getState().setErrorMessage(errorMessage);
        settingsViewModel.notifyStateChanged();
    }
}
