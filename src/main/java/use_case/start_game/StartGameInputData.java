package use_case.start_game;

import entity.GameState;
import entity.Player;

public class StartGameInputData {

    private final GameState.GameMode mode;
    private final Player[] players;

    public StartGameInputData(GameState.GameMode mode,
                              Player[] players) {
        this.mode = mode;
        this.players = players == null ? null : players.clone();
    }

    public GameState.GameMode getMode() {
        return mode;
    }

    public Player[] getPlayers() {
        return players == null ? null : players.clone();
    }
}