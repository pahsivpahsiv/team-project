
package entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

public class GameState {

    public enum GameStatus {
        PLAYING,
        PAUSED,
        ENDED
    }

    public enum GameMode {
        SET,
        ANTI_SET,
        GHOST_SET
    }

    public enum PlayerMode {
        SINGLE,
        MULTI
    }

    // milliseconds
    private long time;
    private CardStuff cardStuff;
    private GameStatus status;
    private GameMode mode;
    private HashMap<Integer, Player> players;
    private PlayerMode playerMode;

    private long clockStartNanos = -1;
    private long pauseStartedNanos = -1;
    private long pausedNanos = 0;

    public GameState(CardStuff cardStuff, GameMode mode, Player[] players) {
        this.time = 0;
        this.cardStuff = Objects.requireNonNull(cardStuff);
        this.status = GameStatus.PLAYING;
        this.mode = Objects.requireNonNull(mode);
        LinkedHashMap<Integer, Player> hashPlayers = new LinkedHashMap<>(); // has to be linked to preserve lobby order
        for (Player player : players) {
            if (hashPlayers.containsKey(player.getId())) {
                throw new IllegalArgumentException(
                        "Two players cannot have the same id");
            }
            hashPlayers.put(player.getId(), player);
        }
        this.players = hashPlayers;
        this.playerMode = PlayerMode.SINGLE;
    }

    public PlayerMode getPlayerMode() {
        return playerMode;
    }

    public void setPlayerMode(PlayerMode playerMode) {
        this.playerMode = playerMode;
    }

    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        if (time < 0) {
            throw new IllegalArgumentException(
                    "Time cannot be negative");
        }
        this.time = time;
    }

    /**
     * Starts timing the game from zero
     *
     * @param nowNanos the current System.nanoTime()
     */
    public void startClock(long nowNanos) {
        clockStartNanos = nowNanos;
        pauseStartedNanos = -1;
        pausedNanos = 0;
    }

    /**
     * Stops counting time while the game is paused
     *
     * @param nowNanos the current System.nanoTime()
     */
    public void pauseClock(long nowNanos) {
        if (clockStartNanos >= 0 && pauseStartedNanos < 0) {
            pauseStartedNanos = nowNanos;
        }
    }

    /**
     * Starts counting time again after a pause (does nothing if you're not paused)
     *
     * @param nowNanos the current System.nanoTime()
     */
    public void resumeClock(long nowNanos) {
        if (pauseStartedNanos >= 0) {
            pausedNanos += nowNanos - pauseStartedNanos;
            pauseStartedNanos = -1;
        }
    }

    /**
     * Stops the clock and stores the time played in millisecond (not counting pauses)
     *
     * @param nowNanos the current System.nanoTime()
     */
    public void stopClock(long nowNanos) {
        if (clockStartNanos < 0) {
            return;
        }
        resumeClock(nowNanos);
        time = TimeUnit.NANOSECONDS.toMillis(Math.max(0, nowNanos - clockStartNanos - pausedNanos));
        clockStartNanos = -1;
    }

    public CardStuff getCardStuff() {
        return cardStuff;
    }

    public void setCardStuff(CardStuff cardStuff) {
        this.cardStuff = Objects.requireNonNull(cardStuff);
    }

    public GameStatus getStatus() {
        return status;
    }

    public void setStatus(GameStatus status) {
        this.status = Objects.requireNonNull(status);
    }

    public GameMode getMode() {
        return mode;
    }

    public void setMode(GameMode mode) {
        this.mode = Objects.requireNonNull(mode);
    }

    public Player getPlayer(int id) {
        return this.players.get(id);
    }

    //Returns every player in this game, in no particular order.
    public ArrayList<Player> getPlayers() {
        return new ArrayList<>(this.players.values());
    }

    public void addPlayer(Player player) {
        if (players.containsKey(player.getId())) {
            throw new IllegalArgumentException(
                    "Two players cannot have the same id");
        }
        players.put(player.getId(), player);
    }

    public void removePlayer(int id) {
        players.remove(id);
    }

    public ArrayList<String> getUsernames() {
        ArrayList<String> usernames = new ArrayList<>();
        for (Player player : players.values()) {
            usernames.add(player.getUsername());
        }
        return usernames;
    }
}
