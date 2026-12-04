package network.client.inputs;


/**
 * Class that decodes and forwards incoming messages to the client-side presenter.
 * I'm not really sure what to call this class.
 */
public interface ClientEntryPoint {
    void incomingMessage(String message);
}
