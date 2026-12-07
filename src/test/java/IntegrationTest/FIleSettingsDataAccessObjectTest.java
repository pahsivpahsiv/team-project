package IntegrationTest;

import data_access.FileSettingsDataAccessObject;
import entity.GameState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.update_settings.SettingsData;
import use_case.update_settings.Theme;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class FileSettingsDataAccessObjectTest {

    private static final SettingsData DEFAULTS =
            new SettingsData(Theme.SYSTEM, false, false, GameState.GameMode.SET);

    @TempDir
    Path tempDir;

    @Test
    void testMissingFileGivesDefaults() {
        Path file = tempDir.resolve("settings.properties");

        FileSettingsDataAccessObject dao = new FileSettingsDataAccessObject(file.toString());

        assertEquals(DEFAULTS, dao.load());
        assertFalse(Files.exists(file));
    }

    @Test
    void testSaveThenReload() throws IOException {
        Path file = tempDir.resolve("settings.properties");
        SettingsData settings = new SettingsData(Theme.DARK, true, true, GameState.GameMode.GHOST_SET);

        new FileSettingsDataAccessObject(file.toString()).save(settings);
        FileSettingsDataAccessObject reloaded = new FileSettingsDataAccessObject(file.toString());

        assertEquals(settings, reloaded.load());
    }

    @Test
    void testLoadReflectsSaveWithoutReload() throws IOException {
        Path file = tempDir.resolve("settings.properties");
        FileSettingsDataAccessObject dao = new FileSettingsDataAccessObject(file.toString());
        SettingsData settings = new SettingsData(Theme.DARK, false, true, GameState.GameMode.ANTI_SET);

        dao.save(settings);

        assertEquals(settings, dao.load());
    }

    @Test
    void testInvalidValuesFallBackToDefaults() throws IOException {
        Path file = tempDir.resolve("settings.properties");
        Files.writeString(file, "theme=PURPLE\ndefaultMode=NOT_A_MODE\nreduceMotion=true\n");

        FileSettingsDataAccessObject dao = new FileSettingsDataAccessObject(file.toString());

        assertEquals(new SettingsData(Theme.SYSTEM, true, false, GameState.GameMode.SET), dao.load());
    }

    @Test
    void testMissingKeysFallBackToDefaults() throws IOException {
        Path file = tempDir.resolve("settings.properties");
        Files.writeString(file, "colorblind=true\n");

        FileSettingsDataAccessObject dao = new FileSettingsDataAccessObject(file.toString());

        assertEquals(new SettingsData(Theme.SYSTEM, false, true, GameState.GameMode.SET), dao.load());
    }

    @Test
    void testSaveToUnwritableLocationThrows() {
        Path file = tempDir.resolve("missing-dir").resolve("settings.properties");
        FileSettingsDataAccessObject dao = new FileSettingsDataAccessObject(file.toString());

        assertThrows(IOException.class, () -> dao.save(DEFAULTS));
        assertEquals(DEFAULTS, dao.load());
    }
}
