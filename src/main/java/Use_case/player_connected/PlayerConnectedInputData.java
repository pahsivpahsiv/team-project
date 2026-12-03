package use_case.player_connected;

import network.messages.InputMessage;

import java.net.Socket;

public record PlayerConnectedInputData(int playerId, Socket socket)  implements InputMessage {
}
