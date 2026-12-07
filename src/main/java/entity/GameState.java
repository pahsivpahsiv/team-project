
package entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;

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

    private long time;
    private CardStuff cardStuff;
    private GameStatus status;
    private GameMode mode;
    private HashMap<Integer, Player> players;
    private PlayerMode playerMode;

    public GameState(CardStuff cardStuff, GameMode mode, Player[] players) {
        this.time = 0;
        this.cardStuff = Objects.requireNonNull(cardStuff);
        this.status = GameStatus.PLAYING;
        this.mode = Objects.requireNonNull(mode);
        HashMap<Integer, Player> hashPlayers = new HashMap<>();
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

    public enum PlayerMode {
        SINGLE_PLAYER,
        MULTIPLAYER
    }

    public void setMode(GameMode mode) {
        this.mode = Objects.requireNonNull(mode);
    }

    public PlayerMode getPlayerMode() {
        return playerMode;
    }

    public void setPlayerMode(PlayerMode playerMode) {
        this.playerMode = Objects.requireNonNull(playerMode);
    }

    public Player getPlayer(int id) {
        return this.players.get(id);
    }

    //Returns every player in this game, in no particular order.
    public ArrayList<Player> getPlayers() {
        return new ArrayList<>(this.players.values());
    }

    public PlayerMode getPlayerMode() {
        return playerMode;
    }

    public void setPlayerMode(PlayerMode playerMode) {
        this.playerMode = playerMode;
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
}
