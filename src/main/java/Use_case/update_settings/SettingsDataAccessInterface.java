package use_case.update_settings;

import java.io.IOException;

public interface SettingsDataAccessInterface {
    SettingsData load();

    void save(SettingsData settings) throws IOException;
}
