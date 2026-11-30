package interface_adapters;

import network.messages.ClientMessage;

public interface PresenterInterface {
    void prepareSuccessView(ClientMessage input);
    void prepareFailureView(ClientMessage input);
}
