package network.server;

import network.server.inputs.ServerSocketReceiver;
import network.server.outputs.ServerBroadcasterManager;
import network.server.outputs.ServerPresenter;
import network.shared.GameQueue;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * This is the class responsible for opening a listening port, and accepting each incoming player.
 * Unless there is a player limit, it should just keep accepting players.
 * ServerSocket.accept() waits on a port until someone connects.
 * I'm not too sure how it works.
 * TODO: Implement this class.
 * Currently has a temporary scaffold for taking input, but not outputs.
 */
public class ServerConnector implements Runnable {
    // This was previously 5000 but apparently that's taken on Mac so I made it better
    public static final int PORT = 6767;

    private final ServerSocket listener;
    private final List<Thread> connections;
    private final GameQueue queue;
    private final int playerId;
    private final ServerBroadcasterManager broadcasterManager;
    public ServerConnector(GameQueue queue, int playerId, ServerBroadcasterManager broadcasterManager){
        this.queue = queue;
        this.playerId = playerId;
        this.broadcasterManager = broadcasterManager;
        this.connections = new ArrayList<Thread>();
        try {
            this.listener = new ServerSocket(PORT);
            System.out.println("(ServerConnector) Port opened!");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    public void run(){
        while (true){
            try {
                System.out.println("(ServerConnector) Waiting for connection!");
                Socket socket = listener.accept(); // blocking operation
                /* ServerSocketReceiver is a runnable that listens for client inputs.
                 * Consider using an ExecutorService rather than manually creating threads. */
                int playerId = ThreadLocalRandom.current().nextInt();
                Thread t = new Thread(new ServerSocketReceiver(socket,queue,playerId));
                t.start();
                connections.add(t);
                broadcasterManager.addPlayer(playerId, socket);
                System.out.println("(ServerConnector) Connection Successful: " + socket.toString());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
