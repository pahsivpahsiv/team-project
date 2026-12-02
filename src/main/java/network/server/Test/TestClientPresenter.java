package network.server.Test;

import interface_adapters.PresenterInterface;
import network.messages.ClientMessage;

public class TestClientPresenter implements PresenterInterface {
    @Override
    public void prepareSuccessView(ClientMessage input) {
        System.out.println("(TestClientPresenter) Successfully Executed. Message: " + ((TestMessage)input).body());
    }

    @Override
    public void prepareFailureView(ClientMessage input) {

    }
}
