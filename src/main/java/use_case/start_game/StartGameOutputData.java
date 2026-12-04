package use_case.start_game;

import entity.GameState;
import network.messages.NetworkMessage;

import java.util.List;
import java.util.ArrayList;

public class StartGameOutputData implements NetworkMessage {

    private final GameState.GameMode mode;
    private final GameState.GameStatus status;
    private final long time;
    private final List<Integer> field;

    public StartGameOutputData(GameState.GameMode mode,
                               GameState.GameStatus status,
                               long time,
                               List<Integer> field) {
        this.mode = mode;
        this.status = status;
        this.time = time;
        this.field = new ArrayList<>(field);
    }

    public GameState.GameMode getMode() {
        return mode;
    }

    public GameState.GameStatus getStatus() {
        return status;
    }

    public long getTime() {
        return time;
    }

    public List<Integer> getField() {
        return new ArrayList<>(field);
    }
}