package use_case.player_disconnected;

import network.messages.NetworkMessage;

import java.util.ArrayList;

public record PlayerDisconnectedOutputData(int playerId, ArrayList<String> usernames) implements NetworkMessage {
}
