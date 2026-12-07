package use_case.update_settings;

import entity.GameState;

public record UpdateSettingsInputData(Theme theme, Boolean reduceMotion, Boolean colorblind,
                                      GameState.GameMode defaultMode) {}
