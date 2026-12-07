package interface_adapters.settings;

import java.util.ArrayList;

public class SettingsState {

    private String theme;
    private ArrayList<String> themeOptions = new ArrayList<>();
    private boolean reduceMotion;
    private boolean colorblind;
    private String defaultMode;
    private ArrayList<String> defaultModeOptions = new ArrayList<>();
    private String errorMessage;

    public String getTheme() {
        return theme;
    }

    public void setTheme(String theme) {
        this.theme = theme;
    }

    public ArrayList<String> getThemeOptions() {
        return themeOptions;
    }

    public void setThemeOptions(ArrayList<String> themeOptions) {
        this.themeOptions = themeOptions;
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

    public String getDefaultMode() {
        return defaultMode;
    }

    public void setDefaultMode(String defaultMode) {
        this.defaultMode = defaultMode;
    }

    public ArrayList<String> getDefaultModeOptions() {
        return defaultModeOptions;
    }

    public void setDefaultModeOptions(ArrayList<String> defaultModeOptions) {
        this.defaultModeOptions = defaultModeOptions;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
