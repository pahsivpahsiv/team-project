package network.client.outputs;


import network.messages.NetworkRequest;
import network.shared.SocketBroadcaster;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
/**
 * TODO: Check this works as intended. May need to update.
 * Also, I think I want to mimic the structure of SocketReceiver.
 * Where both the Server and Client extend the same mostly feature-complete class.
 */
public class ClientSocketBroadcaster extends SocketBroadcaster implements ClientOutput{
    public ClientSocketBroadcaster(Socket socket) throws IOException {
        super(socket);
    }
}
