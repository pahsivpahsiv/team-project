package use_case.player_connected;

import network.messages.NetworkMessage;

import java.net.Socket;

public record PlayerConnectedOutputData(int playerId, Socket socket) implements NetworkMessage {
}
