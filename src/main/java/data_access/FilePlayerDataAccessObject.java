
package data_access;

import use_case.set_username.SetUsernameUserDataAccessInterface;
import entity.Player;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

/**
 * File-based DAO for storing player information.
 * Each record contains username, player ID, and best time.
 */
public class FilePlayerDataAccessObject
        implements SetUsernameUserDataAccessInterface {

    private final File txtFile;
    private final Map<String, Player> players = new HashMap<>();
    private String currentUsername;

    public FilePlayerDataAccessObject(String filePath) {
        txtFile = new File(filePath);

        if (txtFile.exists()) {
            try (BufferedReader reader =
                         new BufferedReader(new FileReader(txtFile))) {

                String line;

                while ((line = reader.readLine()) != null) {
                    if (!line.isBlank()) {
                        String[] data = line.split("\t", -1);

                        if (data.length != 3) {
                            throw new IllegalArgumentException(
                                    "Invalid player record: " + line);
                        }

                        int id = Integer.parseInt(data[1]);
                        Player player = new Player(data[0], id);
                        long bestTime = Long.parseLong(data[2]);

                        if (bestTime != -1) {
                            player.updateBestTime(bestTime);
                        }

                        players.put(player.getUsername(), player);
                    }
                }
            }
            catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        else {
            saveToFile();
        }
    }

    /**
     * Persists all players to the TXT file.
     */
    private void saveToFile() {
        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(txtFile))) {

            for (Player player : players.values()) {
                writer.write(player.getUsername()
                        + "\t" + player.getId()
                        + "\t" + player.getBestTime());
                writer.newLine();
            }
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean existsByName(String username) {
        return players.containsKey(username);
    }

    @Override
    public int getNextPlayerId() {
        int nextId = 0;

        for (Player player : players.values()) {
            nextId = Math.max(nextId, player.getId() + 1);
        }

        return nextId;
    }

    @Override
    public void save(Player player) {
        players.put(player.getUsername(), player);
        saveToFile();
    }

    @Override
    public Player get(String username) {
        return players.get(username);
    }

    @Override
    public void setCurrentUsername(String username) {
        currentUsername = username;
    }

    @Override
    public String getCurrentUsername() {
        return currentUsername;
    }
}
