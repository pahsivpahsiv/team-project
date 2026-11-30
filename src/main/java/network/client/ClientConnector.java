package network.client;

import network.client.inputs.ClientEntryPoint;
import network.client.inputs.ClientSocketReceiver;
import network.client.outputs.ClientSocketBroadcaster;

import java.io.IOException;
import java.net.Socket;
import java.util.concurrent.*;

/**
 * Client-side equivalent to ServerConnector.
 * Responsible for creating SocketReceivers and SocketBroadcasters. Kinda like a builder.
 * Kinda jank right now. Implementation is temporary. TODO: Fix this.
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
            socket = future.get();
        } finally {
            executor.shutdown();
        }
    }

    /**
     * Remember to send PlayerConnected over the network.
     * @return
     * @throws IOException
     */
    public ClientSocketBroadcaster getBroadCaster() throws IOException{
        return new ClientSocketBroadcaster(socket);
    }

    /**
     * Remember to wrap it in a thread and start the thread.
     * @param destination
     * @return
     * @throws IOException
     */
    public ClientSocketReceiver getReceiver(ClientEntryPoint destination) throws IOException {
        return new ClientSocketReceiver(socket, destination);
    }
}
