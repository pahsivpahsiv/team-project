package interface_adapters;

import network.messages.NetworkMessage;

/**
 * Interface for all server-side controllers. Used by network layer to store the controllers.
 */
public interface ControllerInterface {
    void execute(NetworkMessage input);
}
