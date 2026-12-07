package interface_adapters.player_connected;

import interface_adapters.clientout.NetworkInputBoundary;
import network.messages.MessageType;
import network.messages.NetworkMessage;
import use_case.player_connected.PlayerConnectedInputBoundary;
import use_case.player_connected.PlayerConnectedInputData;
import use_case.set_check.SetCheckInputData;

import java.util.ArrayList;

public class PlayerConnectedController {
    // I commented this file out since it's not used anywhere and had a compile error
//    private final NetworkInputBoundary networkInputBoundary;
//
//    public PlayerConnectedController(NetworkInputBoundary networkInputBoundary) {
//        this.networkInputBoundary = networkInputBoundary;
//    }
//
//    public void execute(String username) {
//        PlayerConnectedInputData message = new PlayerConnectedInputData(username);
//        networkInputBoundary.sendMessage(
//                MessageType.PLAYER_CONNECTED, message);
//    }
}
