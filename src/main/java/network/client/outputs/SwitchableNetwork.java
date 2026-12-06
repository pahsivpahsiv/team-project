package network.client.outputs;

import interface_adapters.clientout.NetworkInputBoundary;
import network.messages.MessageType;
import network.messages.NetworkMessage;

// since controllers need an implementation of NetworkInputBoundary anyway
public class SwitchableNetwork implements NetworkInputBoundary {
    private NetworkInputBoundary delegate = null;

    public void connect(NetworkInputBoundary delegate) { this.delegate = delegate; }
    public void disconnect() { this.delegate = null; }

    @Override
    public void sendMessage(MessageType type, NetworkMessage message) {
        if (delegate == null) {
            System.out.println("(SwitchableNetwork) Dropped " + type + ": not connected.");
            return;
        }
        delegate.sendMessage(type, message);
    }
}
