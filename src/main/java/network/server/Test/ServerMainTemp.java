package network.server.Test;

import entity.CardStuff;
import entity.GameState;
import entity.Player;
import network.messages.NetworkMessage;
import network.messages.MessageType;
import network.server.outputs.ServerBroadcasterManager;
import network.shared.CommandFactory;
import network.shared.GameQueue;
import network.server.ServerConnector;
import network.server.outputs.ServerPresenter;
import use_case.player_connected.PlayerConnectedInputBoundary;
import use_case.player_connected.PlayerConnectedInputData;
import use_case.player_connected.PlayerConnectedInteractor;

import java.io.IOException;
import java.util.HashMap;
import java.util.concurrent.DelayQueue;
import java.util.function.Function;

import static network.messages.MessageType.PLAYER_CONNECTED;
import static network.messages.MessageType.TEST_MESSAGE;

/**
 * For testing only. Has yet to be used.
 */
public class ServerMainTemp {

    public static void main(String[] args) throws IOException {
        var executors = new HashMap<MessageType, Function<NetworkMessage, Runnable>>();
        var broadcasterManager = new ServerBroadcasterManager();
        var serverPresenter = new ServerPresenter(broadcasterManager);
        var gameState = new GameState(new CardStuff(), GameState.GameMode.SET, new Player[] {});
        PlayerConnectedInputBoundary playerConnected = new PlayerConnectedInteractor(serverPresenter,gameState);
        executors.put(
                PLAYER_CONNECTED,
                data -> {
                    PlayerConnectedInputData input = (PlayerConnectedInputData) data;
                    return () -> playerConnected.execute(input);
                });
        TestController controller = new TestController(serverPresenter);
        executors.put(
                TEST_MESSAGE,
                data -> {
                    TestMessage input = (TestMessage) data;
                    return () -> controller.execute(input);
                });
        CommandFactory factory = new CommandFactory(executors);
        GameQueue game = new GameQueue(factory, new DelayQueue<>(), broadcasterManager);
        var connector = new ServerConnector(game, 0, broadcasterManager);
        Thread t = new Thread(connector);
        t.start();
        game.run();
    }
}
