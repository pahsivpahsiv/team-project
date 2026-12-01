package use_case.player_connected;

import java.net.Socket;

public record PlayerConnectedInputData(int playerId, Socket socket) {
}
