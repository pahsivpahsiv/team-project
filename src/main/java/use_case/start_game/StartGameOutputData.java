package use_case.start_game;

import entity.GameState;
import network.messages.NetworkMessage;

import java.util.List;
import java.util.ArrayList;

public record StartGameOutputData(
        GameState.GameMode mode,
        GameState.PlayerMode playerMode,
        GameState.GameStatus status,
        long time,
        List<Integer> field
) implements NetworkMessage {

    public StartGameOutputData {
        field = new ArrayList<>(field);
    }

    @Override
    public List<Integer> field() {
        return new ArrayList<>(field);
    }
}
