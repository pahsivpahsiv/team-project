package network.server.inputs;

import network.shared.GameQueue;
import network.shared.SocketReceiver;

import java.io.IOException;
import java.net.Socket;

/**
 * Implements SocketReceiver.
 * A *Runnable* that receives messages from client and passes them to GameQueue.
 */
public class ServerSocketReceiver extends SocketReceiver {
    private final int playerId;
    private final GameQueue queue;
    public ServerSocketReceiver(Socket socket, GameQueue queue, int playerId) throws IOException {
        super(socket);
        this.queue = queue;
        this.playerId = playerId;
    }
    @Override
    protected void send(String message){
        queue.incomingMessage(message, playerId);
    }
}
