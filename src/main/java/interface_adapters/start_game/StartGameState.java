package interface_adapters.start_game;

import entity.GameState;
import java.util.ArrayList;
import java.util.List;

public class StartGameState {

    private GameState.GameMode mode;
    private GameState.GameStatus status;
    private long time;
    private List<Integer> field = new ArrayList<>();
    private String errorMessage;
    private boolean gameStarted;
    private GameState.PlayerMode playerMode;

    public GameState.GameMode getMode() {
        return mode;
    }

    public void setMode(GameState.GameMode mode) {
        this.mode = mode;
    }

    public GameState.PlayerMode getPlayerMode() {
        return playerMode;
    }

    public void setPlayerMode(GameState.PlayerMode playerMode) {
        this.playerMode = playerMode;
    }

    public GameState.GameStatus getStatus() {
        return status;
    }

    public void setStatus(GameState.GameStatus status) {
        this.status = status;
    }

    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        this.time = time;
    }

    public List<Integer> getField() {
        return new ArrayList<>(field);
    }

    public void setField(List<Integer> field) {
        this.field = new ArrayList<>(field);
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public boolean isGameStarted() {
        return gameStarted;
    }

    public void setGameStarted(boolean gameStarted) {
        this.gameStarted = gameStarted;
    }
}