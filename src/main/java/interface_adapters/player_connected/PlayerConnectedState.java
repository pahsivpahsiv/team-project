package interface_adapters.player_connected;

public class PlayerConnectedState {

    private int playerId;
    private String errorMessage;

    public int getPlayerId() {
        return playerId;
    }

    public void  setPlayerId(int playerId) {
        this.playerId = playerId;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
