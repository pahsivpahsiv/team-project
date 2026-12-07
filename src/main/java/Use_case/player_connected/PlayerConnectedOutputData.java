package use_case.player_connected;

import network.messages.NetworkMessage;

import java.net.Socket;
import java.util.ArrayList;

public record PlayerConnectedOutputData(int playerId, ArrayList<String> usernames) implements NetworkMessage {}