package network.server.Test;

import interface_adapters.ControllerInterface;
import network.messages.message_types.MessageType;
import network.server.GameQueue;
import network.server.ServerConnector;
import network.server.outputs.ServerPresenter;

import java.io.IOException;
import java.util.HashMap;

import static network.messages.message_types.MessageType.PLAYER_CONNECTED;
import static network.messages.message_types.MessageType.TEST_MESSAGE;

/**
 * For testing only. Has yet to be used.
 */
public class ServerMainTemp {

    public static void main(String[] args) throws IOException {
        var controllerMap = new HashMap<MessageType, ControllerInterface>();
        var serverPresenter = new ServerPresenter();
        controllerMap.put(PLAYER_CONNECTED,new TestController(serverPresenter));
        controllerMap.put(TEST_MESSAGE,new TestController(serverPresenter));
        GameQueue game = new GameQueue(controllerMap);
        var connector = new ServerConnector(game, serverPresenter);
        Thread t = new Thread(connector);
        t.start();
        game.run();
    }
}
