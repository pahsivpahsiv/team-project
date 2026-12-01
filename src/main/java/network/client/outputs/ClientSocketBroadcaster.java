package network.client.outputs;


import network.messages.NetworkRequest;
import network.shared.SocketBroadcaster;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
/**
 * Client-side broadcaster. Sends messages over the network. Needs to be given a socket.
 */
public class ClientSocketBroadcaster extends SocketBroadcaster implements ClientOutput{
    public ClientSocketBroadcaster(Socket socket) throws IOException {
        super(socket);
    }
}
