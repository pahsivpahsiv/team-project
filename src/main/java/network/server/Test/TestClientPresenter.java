package network.server.Test;

import interface_adapters.PresenterInterface;
import network.messages.NetworkMessage;

public class TestClientPresenter implements PresenterInterface {
    @Override
    public void prepareSuccessView(NetworkMessage input) {
        System.out.println("(TestClientPresenter) Successfully Executed. Message: " + ((TestMessage)input).body());
    }

    @Override
    public void prepareFailureView(NetworkMessage input) {

    }
}
