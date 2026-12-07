package network.shared;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;

/**
 * Forwards incoming requests to MessageDestination (e.g. GameQueue).
 * This class may be sufficient on its own,
 * given the client and server implementation are currently identical.
 */
public abstract class SocketReceiver implements Runnable {
    private final BufferedReader in;
    private final Socket socket;
    public SocketReceiver(Socket socket) throws IOException {
        this.socket = socket;
        this.in = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
        );
    }

    @Override
    public void run() {
        try {
            String message;
            handshake(in.readLine());
            while ((message = in.readLine()) != null) {
                // readLine() returns null when connection terminates, otherwise blocks until input
                send(message);
            }
        } catch (IOException e) {
            // Normal for this to occur when someone leaves the lobby so I removed the stack trace
            System.out.println("(SocketReceiver) Connection closed: " + e.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
            disconnected();
        }
    }
    protected abstract void send(String message);
    protected abstract void handshake(String message);

    /**
     * Called when the connection closes for some reason
     */
    protected void disconnected() {
    }
}
