package interface_adapters.settings;

import entity.GameState;
import use_case.update_settings.Theme;

public class SettingsState {

    private Theme theme;
    private boolean reduceMotion;
    private boolean colorblind;
    private GameState.GameMode defaultMode;
    private String errorMessage;

    public Theme getTheme() {
        return theme;
    }

    public void setTheme(Theme theme) {
        this.theme = theme;
    }

    public boolean isReduceMotion() {
        return reduceMotion;
    }

    public void setReduceMotion(boolean reduceMotion) {
        this.reduceMotion = reduceMotion;
    }

    public boolean isColorblind() {
        return colorblind;
    }

    public void setColorblind(boolean colorblind) {
        this.colorblind = colorblind;
    }

    public GameState.GameMode getDefaultMode() {
        return defaultMode;
    }

    public void setDefaultMode(GameState.GameMode defaultMode) {
        this.defaultMode = defaultMode;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
