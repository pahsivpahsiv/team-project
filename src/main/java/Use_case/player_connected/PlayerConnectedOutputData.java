package use_case.player_connected;

import network.messages.OutputMessage;

import java.net.Socket;

public record PlayerConnectedOutputData(int playerId, Socket socket) implements OutputMessage {
}
