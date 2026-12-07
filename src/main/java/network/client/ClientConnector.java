package network.client;

import network.client.inputs.ClientSocketReceiver;
import network.client.outputs.ClientSocketBroadcaster;
import network.shared.GameQueue;

import java.io.IOException;
import java.net.Socket;
import java.util.concurrent.*;
import java.util.function.Consumer;

/**
 * Client-side equivalent to ServerConnector.
 * Responsible for creating SocketReceivers and SocketBroadcasters. Kinda like a builder.
 */
public class ClientConnector {

    private class SocketConnector implements Callable<Socket> {

        private final String host;
        private final int port;

        public SocketConnector(String host, int port) {
            this.host = host;
            this.port = port;
        }

        @Override
        public Socket call() throws IOException {
            return new Socket(host, port);
        }
    }

    private final Socket socket;

    /**
     * Blocking operation. Possibly temporary but doesn't necessarily have to be. Convenient for now.
     */
    public ClientConnector(String host, int port) throws InterruptedException, ExecutionException{
        ExecutorService executor = Executors.newSingleThreadExecutor();

        Future<Socket> future = executor.submit(
                new SocketConnector(host, port)
        );
        try {
            System.out.println("(ClientConnector) Connecting to host.");
            socket = future.get();
            System.out.println("(ClientConnector) Connection successful.");
        } finally {
            executor.shutdown();
        }
    }

    /**
     * Fetches the broadcaster. Remember to send username as handshake.
     * @return
     * @throws IOException
     */
    public ClientSocketBroadcaster getBroadCaster() throws IOException{
        System.out.println("(ClientConnector) Fetching broadcaster.");
        return new ClientSocketBroadcaster(socket);
    }

    /**
     * Remember to wrap it in a thread and start the thread.
     * @param destination
     * @return
     * @throws IOException
     */
    public ClientSocketReceiver getReceiver(GameQueue destination) throws IOException {
        System.out.println("(ClientConnector) Fetching receiver.");
        return new ClientSocketReceiver(socket, destination);
    }

    // overload that reports the ID back and callbacks (calls back?) when the connection closes
    public ClientSocketReceiver getReceiver(GameQueue destination, Consumer<Integer> onPlayerId,
                                            Runnable onDisconnect) throws IOException {
        return new ClientSocketReceiver(socket, destination, onPlayerId, onDisconnect);
    }
}
