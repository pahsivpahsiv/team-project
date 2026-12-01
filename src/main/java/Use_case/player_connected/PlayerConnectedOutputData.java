package use_case.player_connected;

import java.net.Socket;

public record PlayerConnectedOutputData(int playerId, Socket socket) {
}
