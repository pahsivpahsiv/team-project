package use_case.update_settings;

import java.io.IOException;

public class UpdateSettingsInteractor implements UpdateSettingsInputBoundary {

    private final SettingsDataAccessInterface settingsDataAccessObject;
    private final UpdateSettingsOutputBoundary settingsPresenter;

    public UpdateSettingsInteractor(SettingsDataAccessInterface settingsDataAccessObject,
                                    UpdateSettingsOutputBoundary settingsPresenter) {
        this.settingsDataAccessObject = settingsDataAccessObject;
        this.settingsPresenter = settingsPresenter;
    }

    @Override
    public void execute(UpdateSettingsInputData inputData) {
        final SettingsData current = settingsDataAccessObject.load();

        // I lov ternary!!!!!
        final SettingsData updated = new SettingsData(
                inputData.theme() != null ? inputData.theme() : current.theme(),
                inputData.reduceMotion() != null ? inputData.reduceMotion() : current.reduceMotion(),
                inputData.colorblind() != null ? inputData.colorblind() : current.colorblind(),
                inputData.defaultMode() != null ? inputData.defaultMode() : current.defaultMode());

        try {
            settingsDataAccessObject.save(updated);
        }
        catch (IOException e) {
            // does this count as a type of harm? mayhaps it ought be removed, though mayhaps it ought not be as well
            settingsPresenter.prepareFailView("Settings were not set, you fool, you buffoon, " +
                    "something went wrong!");
            return;
        }

        settingsPresenter.prepareSuccessView(new UpdateSettingsOutputData(updated));
    }
}
