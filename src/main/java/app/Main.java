package app;

import data_access.FileSettingsDataAccessObject;
import view.AppBuilder;
import view.MenuBuilder;
import view.SceneLoader;

import javax.swing.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class Main {
    /**
     * 🐐
     * @param args
     */
    public static void main(String[] args) {

        // --------------------------= FileIO Setup =--------------------------

        // Sets up the app data directories (for image/file IO uploads and such)
        Path appDataDir = Paths.get(System.getProperty("user.home"), ".setgame");
        Path uploadsDir = appDataDir.resolve("uploads");
        try {
            Files.createDirectories(uploadsDir);
        } catch (IOException e) {
            System.out.println("Something went wrong when creating the file directory. " +
                    "Falling back to default resources.");
            // throw new RuntimeException(e); <-- TODO - litigate this better
        }

        // --------------------------= Swing // UI Setup =---------------------------

        System.setProperty("flatlaf.uiScale", "1.3");
        FileSettingsDataAccessObject settingsDataAccess = new FileSettingsDataAccessObject(
                appDataDir.resolve("settings.properties").toString());
        FlatLafSetup.apply(settingsDataAccess.load().theme());

        JFrame application = new AppBuilder(appDataDir, settingsDataAccess)
                .setupApplication()
                .addMenuScene()
                .addSettingsScene()
                .addLobbyScene()
                .addGameScene()
                .addEndGameScene()
                .build();

        application.pack();
        application.setLocationRelativeTo(null);
        application.setVisible(true);
    }
}
