package network.server.outputs;

import network.messages.ErrorMessage;
import network.messages.NetworkMessage;
import network.messages.NetworkRequest;
import network.messages.MessageType;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;

/**
 * Point of entry to Server Outputs.
 * Should be called by Server-side Presenters.
 */
public class ServerPresenter implements ServerOutputBoundary {
    private final ServerBroadcasterManager broadcaster;
    public ServerPresenter(ServerBroadcasterManager broadcaster) {
        this.broadcaster = broadcaster;
    }

    @Override
    public void prepareSuccessView(MessageType type, NetworkMessage message) {
        broadcaster.prepareSuccessView(type, message);
    }
    @Override
    public void prepareFailView(String errorMessage) {
        broadcaster.prepareFailView(errorMessage);
    }
}
