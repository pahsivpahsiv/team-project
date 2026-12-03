package interface_adapters;

import network.messages.NetworkMessage;

public interface PresenterInterface {
    void prepareSuccessView(NetworkMessage input);
    void prepareFailureView(NetworkMessage input);
}
