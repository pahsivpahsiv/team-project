package interface_adapters.lobby;

import entity.GameState;

import java.util.ArrayList;

public class LobbyState {
    private ArrayList<String> players = new ArrayList<>();
    private boolean host;
    private String meowFact = "";
    private String errorMessage;
    private GameState.GameMode mode;

    public ArrayList<String> getPlayers() {
        return players;
    }

    public void setPlayers(ArrayList<String> players) {
        this.players = players;
    }

    public boolean isHost() { return host; }
    public void setHost(boolean yesHost) { host = yesHost; }

    public String getMeowFact() {
        return meowFact;
    }

    public void setMeowFact(String meowFact) {
        this.meowFact = meowFact;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public GameState.GameMode getMode() {
        return mode;
    }
    public void setMode(GameState.GameMode mode) {
        this.mode = mode;
    }

}
