package network.server.Test;

import interface_adapters.PresenterInterface;
import network.messages.InputMessage;

public class TestClientPresenter implements PresenterInterface {
    @Override
    public void prepareSuccessView(InputMessage input) {
        System.out.println("(TestClientPresenter) Successfully Executed. Message: " + ((TestMessage)input).body());
    }

    @Override
    public void prepareFailureView(InputMessage input) {

    }
}
