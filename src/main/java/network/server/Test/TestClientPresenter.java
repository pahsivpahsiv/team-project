package network.server.Test;

import network.messages.NetworkMessage;

public class TestClientPresenter {
    public void prepareSuccessView(NetworkMessage input) {
        System.out.println("(TestClientPresenter) Successfully Executed. Message: " + ((TestMessage)input).body());
    }

    public void prepareFailureView(NetworkMessage input) {

    }
}
