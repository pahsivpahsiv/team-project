package data_access;

import entity.GameState;
import use_case.update_settings.SettingsData;
import use_case.update_settings.SettingsDataAccessInterface;
import use_case.update_settings.Theme;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.util.Optional;
import java.util.Properties;

public class FileSettingsDataAccessObject implements SettingsDataAccessInterface {

    private static final String THEME = "theme";
    private static final String REDUCE_MOTION = "reduceMotion";
    private static final String COLORBLIND = "colorblind";
    private static final String DEFAULT_MODE = "defaultMode";

    private static final SettingsData DEFAULTS =
            new SettingsData(Theme.SYSTEM, false, false, GameState.GameMode.SET);

    private final File settingsFile;
    private SettingsData settings;

    public FileSettingsDataAccessObject(String filePath) {
        settingsFile = new File(filePath);
        settings = readFromFile();
    }

    private SettingsData readFromFile() {
        if (!settingsFile.exists()) {
            return DEFAULTS;
        }

        Properties properties = new Properties();
        try (Reader reader = new FileReader(settingsFile)) {
            properties.load(reader);
        }
        catch (IOException e) {
            return DEFAULTS;
        }

        return new SettingsData(
                parseEnum(Theme.class, Optional.ofNullable(properties.getProperty(THEME)), DEFAULTS.theme()),
                parseBoolean(properties.getProperty(REDUCE_MOTION), DEFAULTS.reduceMotion()),
                parseBoolean(properties.getProperty(COLORBLIND), DEFAULTS.colorblind()),
                parseEnum(GameState.GameMode.class, Optional.ofNullable(properties.getProperty(DEFAULT_MODE)),
                        DEFAULTS.defaultMode()));
    }


    /**
     * A common method for all enums since they can't have another base class
     * taken from https://stackoverflow.com/a/1723239, I made it take an optional because we need to check nullity
     * (nullity? probably a word, I know it means something in linalg!)
     * @param <T> Enum type
     * @param c enum type. All enums must be all caps.
     * @param value case-insensitive
     * @param fallback fallback value if value is null
     * @return corresponding enum, or fallback
     */
    public static <T extends Enum<T>> T parseEnum(Class<T> c, Optional<String> value, T fallback) {
        if(value.isEmpty()) return fallback;
        String evaluated = value.get();
        if(c != null) {
            try {
                return Enum.valueOf(c, evaluated.trim().toUpperCase());
            } catch(IllegalArgumentException ex) {
            }
        }
        return fallback;
    }

    private static boolean parseBoolean(String value, boolean fallback) {
        return value == null ? fallback : Boolean.parseBoolean(value);
    }

    @Override
    public SettingsData load() {
        return settings;
    }

    @Override
    public void save(SettingsData settings) throws IOException {
        Properties properties = new Properties();
        properties.setProperty(THEME, settings.theme().name());
        properties.setProperty(REDUCE_MOTION, Boolean.toString(settings.reduceMotion()));
        properties.setProperty(COLORBLIND, Boolean.toString(settings.colorblind()));
        properties.setProperty(DEFAULT_MODE, settings.defaultMode().name());

        try (Writer writer = new FileWriter(settingsFile)) {
            properties.store(writer, null);
        }

        this.settings = settings;
    }
}
