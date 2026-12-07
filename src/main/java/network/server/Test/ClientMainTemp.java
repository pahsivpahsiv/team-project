package network.server.Test;

import interface_adapters.clientout.NetworkInputBoundary;
import network.client.ClientConnector;
import network.client.inputs.ClientSocketReceiver;
import network.messages.NetworkMessage;
import network.messages.MessageType;
import network.client.outputs.ClientOutput;
import network.client.outputs.ClientRequestComposer;
import network.server.ServerConnector;
import network.shared.CommandFactory;
import network.shared.GameQueue;

import java.io.IOException;
import java.util.HashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.function.Function;

/**
 * For testing only. Has yet to be used.
 */
public class ClientMainTemp {
    static void main(String[] args) throws IOException, InterruptedException, ExecutionException {
        // Connect to server (blocks)
        ClientConnector connector = new ClientConnector("localhost", ServerConnector.PORT);
        // Get broadcaster
        ClientOutput broadcaster = connector.getBroadCaster();
        // Get receiver
        var executors = new HashMap<MessageType, Function<NetworkMessage, Runnable>>();

        TestClientPresenter presenter = new TestClientPresenter();
        executors.put(
                MessageType.TEST_RETURN_MESSAGE,
                data -> () -> presenter.prepareSuccessView(data)
        );
        // var presenterMap = new HashMap<MessageType, PresenterInterface>();
        //presenterMap.put(MessageType.TEST_RETURN_MESSAGE,new TestClientPresenter());
        CommandFactory factory = new CommandFactory(executors);
        GameQueue queue = new GameQueue(factory, new LinkedBlockingQueue<>());
        ClientSocketReceiver receiver = connector.getReceiver(queue);
        Thread receiverThread = new Thread(receiver);
        receiverThread.start();

        // Send out requests
        NetworkInputBoundary out = new ClientRequestComposer(broadcaster,567);
        // Send player connected
//        ClientMessage connected = new PlayerConnectedMessage();
//        out.sendMessage(MessageType.PLAYER_CONNECTED,connected);
        // Send test message
        NetworkMessage test = new TestMessage("Hello 101");
        out.sendMessage(MessageType.TEST_MESSAGE,test);

        queue.run();
    }

//    static void main(String[] args) throws IOException, InterruptedException {
//        ClientMessage test = new TestMessage("Hello 101");
//        Socket socket = new Socket("localhost",5000);
//        ClientOutput broadcaster = new ClientSocketBroadcaster(socket);
//        NetworkInputBoundary out = new ClientRequestComposer(broadcaster,5);
//        out.sendMessage(MessageType.TEST_MESSAGE,test);
//
//
//        while (true){
//            System.out.println("hi");
//        }
//    }
}
