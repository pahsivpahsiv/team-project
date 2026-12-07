package network.shared;

import network.messages.NetworkRequest;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;

/**
 *
 */
public class SocketBroadcaster {

    private final Socket socket; // may not need to store
    private final PrintWriter out;
    private final ObjectMapper mapper;

    public SocketBroadcaster(Socket socket) throws IOException {
        this.socket = socket;
        OutputStream outputStream = socket.getOutputStream();
        out = new PrintWriter(outputStream);
        mapper = new ObjectMapper();
    }

    public boolean send(NetworkRequest message){
        out.println(mapper.writeValueAsString(message));
        return !out.checkError();
    }

    /**
     * Used for handshake.
     * @param message
     * @return
     */
    public boolean send(String message){
        out.println(message);
        return !out.checkError();
    }
    public void close() throws IOException {
        socket.close();
    }
}
