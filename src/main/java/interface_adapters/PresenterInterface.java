package interface_adapters;

import network.messages.InputMessage;

public interface PresenterInterface {
    void prepareSuccessView(InputMessage input);
    void prepareFailureView(InputMessage input);
}
