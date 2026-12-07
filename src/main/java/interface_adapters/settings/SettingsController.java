package interface_adapters.settings;

import entity.GameState;
import use_case.update_settings.Theme;
import use_case.update_settings.UpdateSettingsInputBoundary;
import use_case.update_settings.UpdateSettingsInputData;

public class SettingsController {

    private final UpdateSettingsInputBoundary updateSettingsInteractor;

    public SettingsController(UpdateSettingsInputBoundary updateSettingsInteractor) {
        this.updateSettingsInteractor = updateSettingsInteractor;
    }

    public void setTheme(Theme theme) {
        updateSettingsInteractor.execute(new UpdateSettingsInputData(theme, null, null, null));
    }

    public void setReduceMotion(boolean reduceMotion) {
        updateSettingsInteractor.execute(new UpdateSettingsInputData(null, reduceMotion, null, null));
    }

    public void setColorblind(boolean colorblind) {
        updateSettingsInteractor.execute(new UpdateSettingsInputData(null, null, colorblind, null));
    }

    public void setDefaultMode(GameState.GameMode defaultMode) {
        updateSettingsInteractor.execute(new UpdateSettingsInputData(null, null, null, defaultMode));
    }
}
