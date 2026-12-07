package use_case.player_disconnected;

import network.messages.NetworkMessage;

public record PlayerDisconnectedInputData(int playerId) implements NetworkMessage {
}
