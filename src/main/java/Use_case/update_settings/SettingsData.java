package use_case.update_settings;

import entity.GameState;

public record SettingsData(Theme theme, boolean reduceMotion, boolean colorblind, GameState.GameMode defaultMode) {}