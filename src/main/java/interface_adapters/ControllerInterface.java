package interface_adapters;

import network.messages.InputMessage;

/**
 * Interface for all server-side controllers. Used by network layer to store the controllers.
 */
public interface ControllerInterface {
    void execute(InputMessage input);
}
