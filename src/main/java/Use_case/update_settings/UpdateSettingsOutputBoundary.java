package use_case.update_settings;

public interface UpdateSettingsOutputBoundary {
    void prepareSuccessView(UpdateSettingsOutputData outputData);

    void prepareFailView(String errorMessage);
}
