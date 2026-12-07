package use_case.start_game;

import entity.GameState;
import network.messages.NetworkMessage;

import java.util.ArrayList;
import java.util.LinkedHashMap;

public record StartGameOutputData(
        GameState.GameMode mode,
        GameState.PlayerMode playerMode,
        GameState.GameStatus status,
        long time,
        LinkedHashMap<Integer, int[]> cardMap,
        ArrayList<Integer> field
) implements NetworkMessage {

    public StartGameOutputData {
        cardMap = copyField(cardMap);
    }

    @Override
    public LinkedHashMap<Integer, int[]> cardMap() {
        return copyField(cardMap);
    }

    private static LinkedHashMap<Integer, int[]> copyField(
            LinkedHashMap<Integer, int[]> source) {

        LinkedHashMap<Integer, int[]> copy = new LinkedHashMap<>();

        source.forEach((id, characteristics) ->
                copy.put(id, characteristics.clone()));

        return copy;
    }
}