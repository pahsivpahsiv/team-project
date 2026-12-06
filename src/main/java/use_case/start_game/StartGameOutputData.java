package use_case.start_game;

import entity.GameState;
import network.messages.NetworkMessage;

import java.util.LinkedHashMap;

public record StartGameOutputData(
        GameState.GameMode mode,
        GameState.PlayerMode playerMode,
        GameState.GameStatus status,
        long time,
        LinkedHashMap<Integer, int[]> field
) implements NetworkMessage {

    public StartGameOutputData {
        field = copyField(field);
    }

    @Override
    public LinkedHashMap<Integer, int[]> field() {
        return copyField(field);
    }

    private static LinkedHashMap<Integer, int[]> copyField(
            LinkedHashMap<Integer, int[]> source) {

        LinkedHashMap<Integer, int[]> copy = new LinkedHashMap<>();

        source.forEach((id, characteristics) ->
                copy.put(id, characteristics.clone()));

        return copy;
    }
}